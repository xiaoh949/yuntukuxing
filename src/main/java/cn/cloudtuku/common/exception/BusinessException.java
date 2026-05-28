package cn.cloudtuku.common.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message) {
        this(500, message);
    }

    public static BusinessException notFound(String resource) {
        return new BusinessException(404, resource + " not found");
    }

    public static BusinessException badRequest(String message) {
        return new BusinessException(400, message);
    }

    public static BusinessException generationFailed(String message) {
        return new BusinessException(500, "Itinerary generation failed: " + message);
    }
}
