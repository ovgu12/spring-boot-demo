package com.example.boot.common;

import com.example.boot.author.entity.Author;
import com.example.boot.aop.LogCloud;
import com.example.boot.cloud.CloudMeta;
import com.example.boot.cloud.CloudMetaPropertyEditor;
import com.example.boot.common.converter.TrimAttributeConverter;
import com.example.boot.common.validator.CheckAuthorNameContainsXxxImpl;
import com.example.boot.exeption.ApiException;
import com.example.boot.exeption.ApiExceptionHandler;
import com.example.boot.exeption.ErrorCodeEnum;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ComponentUnitTest {

    @Test
    void trimConverterTrimsValuesInBothDirections() {
        var converter = new TrimAttributeConverter();

        assertEquals("value", converter.convertToDatabaseColumn("  value  "));
        assertEquals("value", converter.convertToEntityAttribute("  value  "));
    }

    @Test
    void authorNameConstraintRejectsOnlyCaseInsensitiveXxx() {
        var validator = new CheckAuthorNameContainsXxxImpl();
        var author = new Author();
        var context = mock(jakarta.validation.ConstraintValidatorContext.class);

        author.setName("xXx");
        assertFalse(validator.isValid(author, context));
        author.setName("Ada");
        assertTrue(validator.isValid(author, context));
    }

    @Test
    void cloudMetaEditorSplitsNameAndFeature() {
        var editor = new CloudMetaPropertyEditor();

        editor.setAsText("cloud|rest");

        assertEquals(CloudMeta.builder().name("cloud").feature("rest").build(), editor.getValue());
    }

    @Test
    void apiExceptionFactoriesAndHandlerMapErrorCodesToStatuses() {
        var handler = new ApiExceptionHandler();
        var notFound = handler.handleApiException(ApiException.notFound("missing"));
        var notValid = handler.handleApiException(ApiException.notValid("invalid"));

        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertEquals("missing", notFound.getBody().getMessage());
        assertEquals(ErrorCodeEnum.NOT_FOUND, notFound.getBody().getCode());
        assertEquals(HttpStatus.BAD_REQUEST, notValid.getStatusCode());
        assertEquals(ErrorCodeEnum.NOT_VALID, notValid.getBody().getCode());
        assertEquals("Resource not found", ApiException.notFound().getMessage());
    }

    @Test
    void exceptionHandlerProvidesFallbackMessagesForPersistenceAndValidationErrors() {
        var handler = new ApiExceptionHandler();

        assertEquals("Not found", handler.notFound().getMessage());
        assertEquals("Not valid", handler.notValid().getMessage());
        assertEquals(ErrorCodeEnum.NOT_FOUND, handler.notFound().getCode());
        assertEquals(ErrorCodeEnum.NOT_VALID, handler.notValid().getCode());
    }

    @Test
    void cloudAspectLogsTargetMethodSignature() {
        var joinPoint = mock(JoinPoint.class);
        var signature = mock(Signature.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("rest");

        new LogCloud().logBefore(joinPoint);

        org.mockito.Mockito.verify(signature).getName();
    }

    @Test
    void requestValidationHandlerUsesFirstFieldErrorOrFallback() {
        var handler = new ApiExceptionHandler();
        var exceptionWithError = mock(org.springframework.web.bind.MethodArgumentNotValidException.class);
        var bindingResultWithError = mock(org.springframework.validation.BindingResult.class);
        when(exceptionWithError.getBindingResult()).thenReturn(bindingResultWithError);
        when(bindingResultWithError.getFieldErrors()).thenReturn(java.util.List.of(
                new org.springframework.validation.FieldError("authorDTO", "name", "Name is required")));
        var exceptionWithoutError = mock(org.springframework.web.bind.MethodArgumentNotValidException.class);
        var bindingResultWithoutError = mock(org.springframework.validation.BindingResult.class);
        when(exceptionWithoutError.getBindingResult()).thenReturn(bindingResultWithoutError);
        when(bindingResultWithoutError.getFieldErrors()).thenReturn(java.util.List.of());

        assertEquals("Name is required", handler.requestNotValid(exceptionWithError).getMessage());
        assertEquals("Not valid", handler.requestNotValid(exceptionWithoutError).getMessage());
    }
}

