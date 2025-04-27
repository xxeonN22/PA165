package cz.fi.muni.pa165.api.openapi;

import cz.fi.muni.pa165.rest.exceptionhandling.ApiError;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.lang.annotation.*;

/**
 * Common API responses for endpoints that can fail due to unprocessable input (422).
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ApiResponses({
        @ApiResponse(responseCode = "422", description = "Unprocessable Entity - invalid operation, insufficient resources, etc.",
                content = @Content(schema = @Schema(implementation = ApiError.class),
                        examples = @ExampleObject(value = """
                                {
                                  "statusCode": 422,
                                  "error": "UNPROCESSABLE_ENTITY",
                                  "message": "Invalid operation",
                                  "path": "URL"
                                }
                                """))
        )
})
public @interface ApiUnprocessableEntityResponse {
}