package com.nabob.enums;

import java.util.HashMap;
import java.util.Map;

import lombok.Getter;

@Getter
public enum FileTypeEnum {

    COMMON("common"),
    COMPRESS("compress"),
    EXCEL("excel"),
    PDF("pdf"),
    WORD("word"),
    TEXT("text"),
    IMG("img"),
    AUDIO("audio"),
    VIDEO("video"),
    PPT("ppt"),
    CODE("code"),
    CSV("csv"),
    JSON("json");

    private final String type;

    private static final Map<String, FileTypeEnum> EXTENSION_MAPPER = new HashMap<>();

    static {
        for (FileTypeEnum fileType : values()) {
            switch (fileType) {
                case COMPRESS:
                    EXTENSION_MAPPER.put("zip", fileType);
                    EXTENSION_MAPPER.put("rar", fileType);
                    EXTENSION_MAPPER.put("7z", fileType);
                    break;
                case EXCEL:
                    EXTENSION_MAPPER.put("xlsx", fileType);
                    EXTENSION_MAPPER.put("xls", fileType);
                    break;
                case WORD:
                    EXTENSION_MAPPER.put("docx", fileType);
                    EXTENSION_MAPPER.put("doc", fileType);
                    break;
                case PDF:
                    EXTENSION_MAPPER.put("pdf", fileType);
                    break;
                case TEXT:
                    EXTENSION_MAPPER.put("txt", fileType);
                    break;
                case IMG:
                    EXTENSION_MAPPER.put("jpg", fileType);
                    EXTENSION_MAPPER.put("jpeg", fileType);
                    EXTENSION_MAPPER.put("png", fileType);
                    EXTENSION_MAPPER.put("gif", fileType);
                    EXTENSION_MAPPER.put("bmp", fileType);
                    break;
                case AUDIO:
                    EXTENSION_MAPPER.put("mp3", fileType);
                    break;
                case VIDEO:
                    EXTENSION_MAPPER.put("mp4", fileType);
                    break;
                case PPT:
                    EXTENSION_MAPPER.put("pptx", fileType);
                    EXTENSION_MAPPER.put("ppt", fileType);
                    break;
                case CODE:
                    EXTENSION_MAPPER.put("java", fileType);
                    EXTENSION_MAPPER.put("py", fileType);
                    EXTENSION_MAPPER.put("js", fileType);
                    EXTENSION_MAPPER.put("html", fileType);
                    EXTENSION_MAPPER.put("css", fileType);
                    break;
                case CSV:
                    EXTENSION_MAPPER.put("csv", fileType);
                    break;
                default:
                    EXTENSION_MAPPER.put(fileType.getType(), fileType);
                    break;
            }
        }
    }

    FileTypeEnum(String type) {
        this.type = type;
    }

    public static FileTypeEnum fromExtension(String extension) {
        if (extension == null || extension.isEmpty() || !isValidExtension(extension)) {
            return COMMON;
        }
        try {
            return EXTENSION_MAPPER.getOrDefault(extension.toLowerCase(), COMMON);
        } catch (NullPointerException e) {
            return COMMON;
        }
    }

    private static boolean isValidExtension(String extension) {
        return extension.matches("[a-zA-Z0-9]+");
    }
}
