package com.jiguang.info.util;

import cn.hutool.core.util.StrUtil;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

/**
 * 内容处理工具类
 * 处理富文本、XSS过滤、内容截断等
 * 
 * @author DewuInfo Team
 */
public class ContentUtil {
    
    /**
     * XSS 过滤
     * 使用白名单方式过滤 HTML 内容
     * 
     * @param html HTML内容
     * @return 过滤后的内容
     */
    public static String filterXss(String html) {
        if (StrUtil.isBlank(html)) {
            return html;
        }
        // 使用 Jsoup 的白名单过滤
        // relaxed() 允许常见的富文本标签
        return Jsoup.clean(html, Safelist.relaxed()
                .addAttributes(":all", "style", "class")
                .addTags("span", "div", "p", "br", "hr")
                .addProtocols("img", "src", "http", "https", "data"));
    }
    
    /**
     * 移除 HTML 标签，获取纯文本
     * 
     * @param html HTML内容
     * @return 纯文本
     */
    public static String stripHtml(String html) {
        if (StrUtil.isBlank(html)) {
            return "";
        }
        return Jsoup.parse(html).text();
    }
    
    /**
     * 截断内容
     * 
     * @param content   内容
     * @param maxLength 最大长度
     * @return 截断后的内容
     */
    public static String truncate(String content, int maxLength) {
        if (StrUtil.isBlank(content) || content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength) + "...";
    }
    
    /**
     * 按比例截断内容
     * 
     * @param content 内容
     * @param ratio   截断比例（0-1）
     * @return 截断后的内容
     */
    public static String truncateByRatio(String content, double ratio) {
        if (StrUtil.isBlank(content) || ratio >= 1.0) {
            return content;
        }
        int maxLength = (int) (content.length() * ratio);
        return truncate(content, maxLength);
    }
    
    /**
     * 截断富文本内容（先转纯文本再截断）
     * 
     * @param html      HTML内容
     * @param maxLength 最大长度
     * @return 截断后的纯文本 + 省略号
     */
    public static String truncateHtml(String html, int maxLength) {
        String plainText = stripHtml(html);
        return truncate(plainText, maxLength);
    }
    
    /**
     * 智能截断 HTML 内容（保留格式）
     * 1. 尝试在指定长度后的最近一个闭合标签处截断
     * 2. 使用 Jsoup 自动修复闭合标签
     * 
     * @param html      HTML内容
     * @param maxLength 期望截断长度
     * @return 截断后并修复的 HTML
     */
    public static String truncateHtmlSmart(String html, int maxLength) {
        if (StrUtil.isBlank(html) || html.length() <= maxLength) {
            return html;
        }

        // 寻找最佳截断点（在 maxLength 之后寻找段落结束）
        int cutIndex = maxLength;
        // 搜索范围：maxLength 后 200 字符内
        int searchLimit = Math.min(html.length(), maxLength + 200);
        
        // 尝试寻找段落或换行结束标记
        int pEnd = html.indexOf("</p>", maxLength);
        int divEnd = html.indexOf("</div>", maxLength);
        int brEnd = html.indexOf("<br>", maxLength);
        
        // 找到最近的一个结束标记
        if (pEnd != -1 && pEnd < searchLimit) {
            cutIndex = pEnd + 4;
        } else if (divEnd != -1 && divEnd < searchLimit) {
            cutIndex = divEnd + 6;
        } else if (brEnd != -1 && brEnd < searchLimit) {
            cutIndex = brEnd + 4;
        }

        String subHtml = html.substring(0, cutIndex);
        
        // 使用 Jsoup 清洗并自动补全标签
        return Jsoup.clean(subHtml, Safelist.relaxed()
                .addAttributes(":all", "style", "class")
                .addTags("span", "div", "p", "br", "hr", "img", "strong", "b", "i", "em", "u")
                .addProtocols("img", "src", "http", "https", "data"));
    }

    /**
     * 生成内容摘要
     * 
     * @param content       内容
     * @param summaryLength 摘要长度
     * @return 摘要
     */
    public static String generateSummary(String content, int summaryLength) {
        String plainText = stripHtml(content);
        // 移除多余空白字符
        plainText = plainText.replaceAll("\\s+", " ").trim();
        return truncate(plainText, summaryLength);
    }
    
    /**
     * 手机号脱敏
     * 
     * @param phone 手机号
     * @return 脱敏后的手机号
     */
    public static String maskPhone(String phone) {
        if (StrUtil.isBlank(phone) || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
