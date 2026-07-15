package com.timecore.modules.aiplan.service;

import com.timecore.common.exception.BusinessException;
import com.timecore.common.exception.ErrorCode;
import java.io.InputStream;
import org.apache.tika.exception.WriteLimitReachedException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.pdf.PDFParserConfig;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 学习资料解析服务。
 *
 * <p>AI 不能直接理解 MultipartFile；它需要文本输入。
 * 所以第一步要把 PDF、Markdown、Word 等资料解析成纯文本。</p>
 *
 * <p>这里使用 Apache Tika：
 * AutoDetectParser 会根据文件内容自动识别格式；
 * BodyContentHandler 会提取正文文本。</p>
 */
@Service
public class LearningDocumentParseService {

    /**
     * 最多提取多少字符文本，防止超大文件占用太多内存。
     *
     * <p>文件本身可以很大，例如 1GB；但 AI 生成学习计划不需要读取全部文本。
     * 达到这个文本上限时，Tika 会抛 WriteLimitReachedException，本服务会使用已提取文本继续处理。</p>
     */
    private final int maxTextLength;

    public LearningDocumentParseService(
            @Value("${time-core.ai-plan.max-extracted-text-chars:10485760}") int maxTextLength
    ) {
        this.maxTextLength = maxTextLength;
    }

    /**
     * 把上传文件解析成文本。
     */
    public String parse(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请上传学习资料文件");
        }

        BodyContentHandler handler = new BodyContentHandler(maxTextLength);

        // MultipartFile 的 InputStream 需要 try-with-resources 自动关闭。
        try (InputStream inputStream = file.getInputStream()) {
            // AutoDetectParser 会自动判断文件类型并选择合适解析器。
            AutoDetectParser parser = new AutoDetectParser();
            ParseContext context = new ParseContext();

            // PDF 常见问题是文本顺序混乱、重复叠字。这里给 Tika PDF 解析器加一组更适合学习资料的配置。
            PDFParserConfig pdfConfig = new PDFParserConfig();
            pdfConfig.setSortByPosition(true);
            pdfConfig.setSuppressDuplicateOverlappingText(true);
            pdfConfig.setExtractInlineImages(false);
            context.set(PDFParserConfig.class, pdfConfig);

            // Metadata 暂时不使用，但 Tika 的 parse 方法需要传入。
            parser.parse(inputStream, handler, new Metadata(), context);

            // 清理解析出的文本，再交给学习计划生成服务。
            return clean(handler.toString());
        } catch (Exception e) {
            if (WriteLimitReachedException.isWriteLimitReached(e)) {
                return clean(handler.toString());
            }
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "学习资料解析失败: " + e.getMessage());
        }
    }

    /**
     * 清理文本中的控制字符、多余空白和过多换行。
     */
    private String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.replace('\u0000', ' ')
                .replace('\uFFFD', ' ')
                .replaceAll("[\\t\\x0B\\f\\r]+", " ")
                .replaceAll(" {2,}", " ")
                .replaceAll("(?m)^\\s*$\\n?", "")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
