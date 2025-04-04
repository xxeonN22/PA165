package cz.fi.muni.pa165.api.openapi;

import cz.fi.muni.pa165.rest.exceptionhandling.ApiError;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.lang.annotation.*;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Bad request - validation failed or malformed input",
                content = @Content(schema = @Schema(implementation = ApiError.class),
                        examples = @ExampleObject(value = """
                                {
                                  "statusCode": 400,
                                  "error": "BAD_REQUEST",
                                  "message": "Validation failed",
                                  "path": "URL",
                                  "errors": ["Validation errors"]
                                }
                                """))
        ),
        @ApiResponse(responseCode = "404", description = "Resource not found - entity with given ID doesn't exist",
                content = @Content(schema = @Schema(implementation = ApiError.class),
                        examples = @ExampleObject(value = """
                                {
                                  "statusCode": 404,
                                  "error": "NOT_FOUND",
                                  "message": "XXX not found",
                                  "path": "URL"
                                }
                                """))
        ),
        @ApiResponse(responseCode = "409", description = "Conflict - resource already exists or violates constraints",
                content = @Content(schema = @Schema(implementation = ApiError.class),
                        examples = @ExampleObject(value = """
                                {
                                  "statusCode": 409,
                                  "error": "CONFLICT",
                                  "message": "XXX already exists in the xxx",
                                  "path": "URL"
                                }
                                """))
        ),
        @ApiResponse(responseCode = "500", description = "Internal server error - unexpected failure",
                content = @Content(schema = @Schema(implementation = ApiError.class),
                        examples = @ExampleObject(value = """
                                {
                                  "statusCode": 500,
                                  "error": "INTERNAL_SERVER_ERROR",
                                  "message": "Unexpected error occurred",
                                  "path": "URL"
                                }
                                """))
        )
})
public @interface ApiModificationResponses {
}