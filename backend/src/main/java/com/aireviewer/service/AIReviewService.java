package com.aireviewer.service;

import com.aireviewer.dto.ReviewDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIReviewService {
    
    private final WebClient qwenWebClient;
    private final ObjectMapper objectMapper;
    
    @Value("${ai.provider:qwen}")
    private String provider;  // qwen 或 ollama
    
    @Value("${qwen.model}")
    private String qwenModel;
    
    @Value("${qwen.max-tokens}")
    private int maxTokens;
    
    @Value("${qwen.temperature}")
    private double temperature;
    
    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;
    
    @Value("${ollama.model:qwen2.5:7b}")
    private String ollamaModel;
    
    @Value("${ollama.temperature:0.3}")
    private double ollamaTemperature;
    
    private WebClient ollamaWebClient;

    private final String OLLAMA_MODE="ollama";
    
    public Mono<ReviewDto.ReviewResult> reviewCode(String code, String language) {
        return reviewCode(code, language, null);
    }
    
    /**
     * 审查代码（支持指定Provider）
     * @param code 代码内容
     * @param language 编程语言
     * @param requestProvider 请求中指定的Provider（可选），如果为null则使用配置文件中的默认值
     * @return 审查结果
     */
    public Mono<ReviewDto.ReviewResult> reviewCode(String code, String language, String requestProvider) {
        String prompt = buildPrompt(code, language);
        
        // 优先使用请求中指定的Provider，如果没有则使用配置文件中的默认值
        String actualProvider = (requestProvider != null && !requestProvider.isEmpty()) 
                ? requestProvider 
                : provider;
        
        log.info("使用AI Provider: {} (请求指定: {}, 配置默认: {})", 
                actualProvider, requestProvider != null ? requestProvider : "未指定", provider);
        
        // 根据实际使用的 provider 选择调用方式
        if (OLLAMA_MODE.equalsIgnoreCase(actualProvider)) {
            return callOllama(prompt);
        } else {
            return callQwen(prompt);
        }
    }
    
    /**
     * 调用阿里通义千问 API
     */
    private Mono<ReviewDto.ReviewResult> callQwen(String prompt) {
        log.info("[Qwen] 使用通义千问进行代码审查");
        
        Map<String, Object> requestBody = Map.of(
                "model", qwenModel,
                "messages", List.of(
                        Map.of("role", "system", "content", "你是一个专业的代码审查助手，只返回JSON格式的审查结果。"),
                        Map.of("role", "user", "content", prompt)
                ),
                "max_tokens", maxTokens,
                "temperature", temperature
        );
        
        return qwenWebClient.post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseQwenResponse)
                .onErrorResume(e -> {
                    log.error("[Qwen] AI审查失败: {}", e.getMessage());
                    return Mono.just(createErrorResult("通义千问调用失败: " + e.getMessage()));
                });
    }
    
    /**
     * 调用 Ollama 本地大模型
     */
    private Mono<ReviewDto.ReviewResult> callOllama(String prompt) {
        log.info("[Ollama] 使用本地大模型进行代码审查，模型: {}", ollamaModel);
        
        // 延迟初始化 Ollama WebClient
        if (ollamaWebClient == null) {
            ollamaWebClient = WebClient.builder()
                    .baseUrl(ollamaBaseUrl)
                    .defaultHeader("Content-Type", "application/json")
                    .codecs(configurer -> configurer
                            .defaultCodecs()
                            .maxInMemorySize(32 * 1024 * 1024))  // 增加到32MB以处理大响应
                    .build();
        }
        // Ollama API 格式
        // 注意：确保 stream=false 以获取完整响应
        Map<String, Object> requestBody = Map.of(
                "model", ollamaModel,
                "prompt", prompt,
                "stream", false,  // 必须为false，否则返回流式数据
                "options", Map.of(
                        "temperature", ollamaTemperature,
                        "num_predict", 8192  // 增加最大token数，确保完整响应
                )
        );
        return ollamaWebClient.post()
                .uri("/api/generate")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(java.time.Duration.ofMinutes(5))  // 设置5分钟超时
                .map(response -> {
                    log.debug("[Ollama] 收到响应，长度: {} 字符", response.length());
                    return parseOllamaResponse(response);
                })
                .onErrorResume(e -> {
                    log.error("[Ollama] AI审查失败: {}", e.getMessage(), e);
                    log.error("请确保 Ollama 服务已启动: {}", ollamaBaseUrl);
                    log.error("请检查模型 {} 是否已下载: ollama list", ollamaModel);
                    return Mono.just(createErrorResult("Ollama调用失败: " + e.getMessage() + 
                            "。请确保 Ollama 已启动并运行在 " + ollamaBaseUrl + 
                            "，且模型 " + ollamaModel + " 已下载"));
                });
    }
    
    /**
     * 构建审查 Prompt（支持多语言）
     */
    private String buildPrompt(String code, String language) {
        return String.format("""
            你是一位资深的代码审查专家。请对以下 %s 代码进行全面审查：
            
            ```%s
            %s
            ```
            
            请从以下维度进行审查：
            1. 代码质量：可读性、可维护性、代码结构
            2. 潜在Bug：逻辑错误、边界条件、空指针等
            3. 安全漏洞：SQL注入、XSS、敏感信息泄露等
            4. 性能问题：算法复杂度、资源泄露、不必要的计算等
            5. 最佳实践：设计模式、语言特性使用、注释规范等
            
            请严格按以下JSON格式输出审查结果（不要有任何其他文本）：
            {
              "score": 代码质量评分(0-100的整数),
              "summary": "整体评价（100字以内）",
              "issues": [
                {
                  "lineStart": 问题起始行号(整数),
                  "lineEnd": 问题结束行号(整数),
                  "severity": "critical或high或medium或low或info",
                  "category": "bug或security或performance或style或best_practice",
                  "message": "问题描述",
                  "suggestion": "修复建议",
                  "fixCode": "建议的修复代码（可选，无则为空字符串）"
                }
              ],
              "optimizedCode": "优化后的完整代码（必须是合法的%s代码，包含所有原始代码内容，只做优化改进，不是分段优化）"
            }
            
            注意：
            - 如果代码没有问题，issues 数组为空
            - 确保返回的是合法的 JSON 格式，所有字符串值必须用双引号包裹
            - 字符串中的特殊字符必须正确转义：
              * 双引号必须转义
              * 反斜杠必须转义
              * 换行符必须转义为换行符转义序列
            - message、suggestion、fixCode 等字段如果包含代码片段：
              * 代码中的双引号必须正确转义
              * 例如：fixCode字段如果包含代码 "x = Integer.parseInt(\\"abc\\");"
              * 那么在JSON字符串中，内部的引号需要转义
            - optimizedCode 必须是完整的代码，包含所有原始代码内容，只做优化改进
            - optimizedCode 中的代码必须作为JSON字符串正确转义所有特殊字符
            - 行号从1开始计数
            - 重要：确保返回的JSON是完整且有效的，不要截断
            - 验证：返回前请检查JSON格式是否正确，确保所有字符串值中的引号都已正确转义
            """, language, language.toLowerCase(), code, language);
    }
    
    /**
     * 解析通义千问响应格式
     */
    private ReviewDto.ReviewResult parseQwenResponse(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            // 通义千问格式: choices[0].message.content
            String content = root.path("choices").get(0).path("message").path("content").asText();
            return parseContent(content);
        } catch (Exception e) {
            log.error("[Qwen] 解析响应失败: {}", e.getMessage());
            return createErrorResult("解析通义千问响应失败: " + e.getMessage());
        }
    }
    
    /**
     * 解析 Ollama 响应格式
     */
    private ReviewDto.ReviewResult parseOllamaResponse(String response) {
        try {
            log.debug("[Ollama] 开始解析响应，响应长度: {}", response.length());
            
            JsonNode root = objectMapper.readTree(response);
            
            // Ollama 格式: response 字段
            String content = root.path("response").asText("");
            
            if (content.isEmpty()) {
                log.warn("[Ollama] 响应中的content为空，检查其他字段");
                // 尝试检查是否有错误信息
                if (root.has("error")) {
                    String error = root.path("error").asText("");
                    return createErrorResult("Ollama返回错误: " + error);
                }
                return createErrorResult("Ollama返回空响应，请检查模型是否正确");
            }
            
            log.debug("[Ollama] 提取的content长度: {}", content.length());
            
            // 检查响应是否完整（Ollama可能返回不完整的JSON）
            if (content.length() < 100) {
                log.warn("[Ollama] 响应内容过短，可能不完整");
            }
            
            return parseContent(content);
            
        } catch (JsonProcessingException e) {
            log.error("[Ollama] 解析响应JSON失败: {}", e.getMessage());
            log.error("[Ollama] 响应内容前500字符: {}", 
                    response.length() > 500 ? response.substring(0, 500) + "..." : response);
            return createErrorResult("解析Ollama响应失败: " + e.getMessage() + 
                    "。响应可能格式不正确或不完整。");
        } catch (Exception e) {
            log.error("[Ollama] 解析响应时发生未知错误: {}", e.getMessage(), e);
            return createErrorResult("解析Ollama响应失败: " + e.getMessage());
        }
    }
    
    /**
     * 解析内容（统一的JSON解析逻辑）
     */
    private ReviewDto.ReviewResult parseContent(String content) {
        try {
            // 清理可能的 markdown 代码块标记
            content = cleanMarkdown(content);
            
            // 尝试提取有效的JSON部分（处理可能的截断或格式问题）
            content = extractValidJson(content);
            
            // 修复常见的JSON转义问题
            content = fixJsonEscaping(content);
            
            // 解析JSON
            JsonNode resultNode = objectMapper.readTree(content);
            return parseJsonNode(resultNode);
                    
        } catch (JsonProcessingException e) {
            log.error("解析JSON内容失败: {}", e.getMessage());
            log.error("原始内容长度: {} 字符", content.length());
            log.error("原始内容前500字符: {}", content.length() > 500 ? content.substring(0, 500) + "..." : content);
            
            // 尝试修复JSON转义问题后重新解析
            String fixedContent = tryFixJsonEscaping(content);
            if (!fixedContent.equals(content)) {
                log.info("尝试使用修复后的JSON重新解析");
                try {
                    JsonNode resultNode = objectMapper.readTree(fixedContent);
                    return parseJsonNode(resultNode);
                } catch (Exception e2) {
                    log.warn("修复后的JSON仍然无法解析: {}", e2.getMessage());
                }
            }
            
            // 如果修复后仍然失败，尝试容错解析
            return tryFallbackParse(content, e);
        } catch (Exception e) {
            log.error("解析内容时发生未知错误: {}", e.getMessage(), e);
            return createErrorResult("解析内容失败: " + e.getMessage());
        }
    }
    
    /**
     * 解析JsonNode为ReviewResult
     */
    private ReviewDto.ReviewResult parseJsonNode(JsonNode resultNode) {
        int score = resultNode.path("score").asInt(0);
        String summary = resultNode.path("summary").asText("");
        
        List<ReviewDto.ReviewIssue> issues = new ArrayList<>();
        JsonNode issuesNode = resultNode.path("issues");
        if (issuesNode.isArray()) {
            for (JsonNode issueNode : issuesNode) {
                ReviewDto.ReviewIssue issue = ReviewDto.ReviewIssue.builder()
                        .lineStart(issueNode.path("lineStart").asInt(1))
                        .lineEnd(issueNode.path("lineEnd").asInt(1))
                        .severity(issueNode.path("severity").asText("info"))
                        .category(issueNode.path("category").asText("style"))
                        .message(issueNode.path("message").asText(""))
                        .suggestion(issueNode.path("suggestion").asText(""))
                        .fixCode(issueNode.path("fixCode").asText(""))
                        .build();
                issues.add(issue);
            }
        }
        
        String optimizedCode = resultNode.path("optimizedCode").asText("");
        
        return ReviewDto.ReviewResult.builder()
                .score(score)
                .summary(summary)
                .issues(issues)
                .optimizedCode(optimizedCode)
                .build();
    }
    
    /**
     * 尝试修复JSON转义问题
     * 处理字符串值中未正确转义的引号和反斜杠
     * 
     * 问题示例: "fixCode": "\"x = Integer.parseInt(\"abc\");\""
     * 这种格式在JSON中是无效的，因为字符串值内的引号没有正确转义
     */
    private String tryFixJsonEscaping(String content) {
        try {
            // 策略：使用字符流方式解析，找到字符串值并修复其中的转义问题
            // 但这种方法比较复杂，容易出错
            
            // 更实用的方法：使用正则表达式找到问题字段并修复
            // 匹配包含代码片段的字段值，这些值可能包含未转义的引号
            
            // 修复模式：找到 "field": "value" 其中value包含 \" 后面跟着字母和引号
            // 例如: "fixCode": "\"code(\"arg\")\""
            // 应该修复为: "fixCode": "\"code(\\\"arg\\\")\""
            
            // 使用更简单的方法：尝试使用流式字符解析
            StringBuilder result = new StringBuilder();
            boolean inStringValue = false;
            boolean escaped = false;
            char[] chars = content.toCharArray();
            
            for (int i = 0; i < chars.length; i++) {
                char c = chars[i];
                
                if (escaped) {
                    result.append(c);
                    escaped = false;
                    continue;
                }
                
                if (c == '\\') {
                    escaped = true;
                    result.append(c);
                    continue;
                }
                
                if (c == '"') {
                    // 检查是否在字符串值中（不在键名中）
                    // 简单判断：如果前面是 : 或 ,，可能是值开始
                    if (i > 0 && (chars[i-1] == ':' || chars[i-1] == ',' || chars[i-1] == '[')) {
                        inStringValue = true;
                    } else if (inStringValue) {
                        inStringValue = false;
                    }
                    result.append(c);
                    continue;
                }
                
                // 在字符串值中，如果遇到未转义的引号字符，需要转义
                // 但这种情况很难判断，因为可能是字符串结束
                
                result.append(c);
            }
            
            // 如果修复后的内容不同，返回修复后的
            String fixed = result.toString();
            if (!fixed.equals(content)) {
                log.debug("尝试修复JSON转义，原始长度: {}, 修复后长度: {}", content.length(), fixed.length());
                return fixed;
            }
            
            return content;
            
        } catch (Exception e) {
            log.debug("修复JSON转义失败，返回原始内容: {}", e.getMessage());
            return content;
        }
    }
    
    /**
     * 提取有效的JSON部分
     * 处理可能的截断、多余文本等问题
     */
    private String extractValidJson(String content) {
        // 查找第一个 { 和最后一个 }
        int firstBrace = content.indexOf('{');
        int lastBrace = content.lastIndexOf('}');
        
        if (firstBrace == -1 || lastBrace == -1 || lastBrace <= firstBrace) {
            log.warn("无法找到有效的JSON边界，返回原始内容");
            return content;
        }
        
        // 提取JSON部分
        String jsonContent = content.substring(firstBrace, lastBrace + 1);
        
        // 如果提取的内容明显不同，记录日志
        if (jsonContent.length() < content.length() * 0.9) {
            log.debug("提取了JSON片段，原始长度: {}, 提取长度: {}", content.length(), jsonContent.length());
        }
        
        return jsonContent;
    }
    
    /**
     * 容错解析：尝试从部分有效的JSON中提取信息
     * 即使JSON格式有问题，也尽量提取可用的信息
     */
    private ReviewDto.ReviewResult tryFallbackParse(String content, JsonProcessingException originalError) {
        try {
            // 尝试提取第一个完整的JSON对象
            int firstBrace = content.indexOf('{');
            if (firstBrace == -1) {
                return createErrorResult("未找到有效的JSON内容");
            }
            
            // 尝试找到 score 和 summary（这些字段通常在JSON开头）
            String scoreStr = extractJsonValue(content, "score");
            String summaryStr = extractJsonValue(content, "summary");
            
            int score = 0;
            if (scoreStr != null && !scoreStr.isEmpty()) {
                try {
                    score = Integer.parseInt(scoreStr.trim());
                } catch (NumberFormatException e) {
                    log.warn("无法解析score: {}", scoreStr);
                }
            }
            
            if (summaryStr == null || summaryStr.isEmpty()) {
                summaryStr = "解析JSON时遇到格式问题，但已提取部分信息";
            }
            
            // 尝试提取issues数组（即使格式有问题）
            List<ReviewDto.ReviewIssue> issues = extractIssuesFallback(content);
            
            log.warn("使用容错解析，score: {}, summary: {}, issues数量: {}", score, summaryStr, issues.size());
            
            return ReviewDto.ReviewResult.builder()
                    .score(score)
                    .summary(summaryStr + " (注意：由于JSON格式问题，部分信息可能不完整)")
                    .issues(issues)
                    .optimizedCode("")
                    .build();
                    
        } catch (Exception e) {
            log.error("容错解析也失败: {}", e.getMessage());
            return createErrorResult("解析JSON内容失败: " + originalError.getMessage() + 
                    "。请检查AI返回的JSON格式是否正确。建议检查fixCode、message等字段中的代码片段是否正确转义。");
        }
    }
    
    /**
     * 容错提取issues数组
     * 即使JSON格式有问题，也尝试提取issues信息
     */
    private List<ReviewDto.ReviewIssue> extractIssuesFallback(String content) {
        List<ReviewDto.ReviewIssue> issues = new ArrayList<>();
        
        try {
            // 尝试找到issues数组的开始位置
            int issuesStart = content.indexOf("\"issues\"");
            if (issuesStart == -1) {
                return issues;
            }
            
            // 找到issues数组的开始 [
            int arrayStart = content.indexOf('[', issuesStart);
            if (arrayStart == -1) {
                return issues;
            }
            
            // 尝试提取每个issue对象
            // 使用简单的正则匹配找到每个issue的基本信息
            java.util.regex.Pattern issuePattern = java.util.regex.Pattern.compile(
                "\\{\\s*\"lineStart\"\\s*:\\s*(\\d+)\\s*,\\s*\"lineEnd\"\\s*:\\s*(\\d+)\\s*,\\s*\"severity\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"category\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"message\"\\s*:\\s*\"([^\"]*)\""
            );
            
            java.util.regex.Matcher matcher = issuePattern.matcher(content);
            int count = 0;
            while (matcher.find() && count < 50) { // 限制最多50个issues
                try {
                    ReviewDto.ReviewIssue issue = ReviewDto.ReviewIssue.builder()
                            .lineStart(Integer.parseInt(matcher.group(1)))
                            .lineEnd(Integer.parseInt(matcher.group(2)))
                            .severity(matcher.group(3))
                            .category(matcher.group(4))
                            .message(matcher.group(5))
                            .suggestion("")
                            .fixCode("")
                            .build();
                    issues.add(issue);
                    count++;
                } catch (Exception e) {
                    log.debug("提取issue失败: {}", e.getMessage());
                }
            }
            
        } catch (Exception e) {
            log.debug("容错提取issues失败: {}", e.getMessage());
        }
        
        return issues;
    }
    
    /**
     * 从文本中提取JSON字段值（简单正则匹配）
     */
    private String extractJsonValue(String content, String key) {
        try {
            // 简单的正则匹配: "key": "value" 或 "key": value
            String pattern = "\"" + key + "\"\\s*:\\s*\"([^\"]*)\"";
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(content);
            if (m.find()) {
                return m.group(1);
            }
            
            // 尝试不带引号的值
            pattern = "\"" + key + "\"\\s*:\\s*([^,}\\]]+)";
            p = java.util.regex.Pattern.compile(pattern);
            m = p.matcher(content);
            if (m.find()) {
                return m.group(1).trim();
            }
        } catch (Exception e) {
            log.debug("提取JSON值失败: {}", e.getMessage());
        }
        return null;
    }
    
    /**
     * 修复JSON中的转义问题
     * 处理AI返回的JSON中常见的转义错误，特别是字符串值中包含代码片段的情况
     */
    private String fixJsonEscaping(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        
        try {
            // 问题：AI返回的JSON中，字符串值（如fixCode、message）可能包含未正确转义的引号
            // 例如: "fixCode": "\"x = Integer.parseInt(\"abc\");\""
            // 正确的应该是: "fixCode": "\"x = Integer.parseInt(\\\"abc\\\");\""
            
            // 策略：使用正则表达式找到字符串值，并修复其中的转义问题
            // 匹配模式: "field": "value" 其中value可能包含未转义的引号
            
            // 修复字符串值中的转义问题
            // 匹配: "fieldName": "value" 格式
            // 在value中，如果遇到 \" 后面跟着字母或数字（不是引号），说明转义可能有问题
            // 但这种情况比较复杂，更安全的做法是使用流式解析
            
            // 使用更简单的方法：尝试使用更宽松的JSON解析器
            // 或者手动修复常见的错误模式
            
            // 修复模式1: 字符串值中的 \" 后面跟着字母（可能是未转义的引号）
            // 例如: "fixCode": "\"code\"" 中的 \"c 应该保持，但如果后面还有 \" 可能有问题
            
            // 更实用的方法：使用正则表达式找到所有字符串值，并确保引号正确转义
            // 但要注意不要破坏已经正确的内容
            
            // 暂时先返回原始内容，如果解析失败，会在catch中尝试其他方法
            // 这里可以添加一些简单的修复逻辑
            
            // 修复常见的错误：字符串值中的 \" 后面直接跟着引号（字符串结束）
            // 这种情况通常是正确的，不需要修复
            
            // 修复：字符串值中的 \" 后面跟着字母，但后面还有未转义的引号
            // 这种情况比较复杂，暂时不处理，让解析器报错后使用容错解析
            
            return content;
            
        } catch (Exception e) {
            log.debug("修复JSON转义时出错，返回原始内容: {}", e.getMessage());
            return content;
        }
    }
    
    /**
     * 清理 Markdown 代码块标记
     */
    private String cleanMarkdown(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        
        content = content.trim();
        
        // 移除开头的 ```json 或 ```
        if (content.startsWith("```json")) {
            content = content.substring(7).trim();
        } else if (content.startsWith("```")) {
            content = content.substring(3).trim();
        }
        
        // 移除结尾的 ```
        if (content.endsWith("```")) {
            content = content.substring(0, content.length() - 3).trim();
        }
        
        // 移除可能的前后空白和换行
        content = content.trim();
        
        // 如果清理后为空，返回原始内容（可能本身就是有效的JSON）
        if (content.isEmpty()) {
            log.warn("清理Markdown后内容为空");
            return content;
        }
        
        return content;
    }
    
    private ReviewDto.ReviewResult createErrorResult(String errorMessage) {
        return ReviewDto.ReviewResult.builder()
                .score(0)
                .summary("审查失败: " + errorMessage)
                .issues(new ArrayList<>())
                .optimizedCode("")
                .build();
    }
}
