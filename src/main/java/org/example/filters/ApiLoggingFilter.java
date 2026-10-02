package org.example.filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.example.data.ConfigManager;
import org.example.logger.Log;


public final class ApiLoggingFilter implements Filter {
    private static final String LOG_NAME = "Http";

    @Override
    public Response filter(FilterableRequestSpecification request,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {
        Log.write(LOG_NAME, "%s %s".formatted(request.getMethod(), request.getURI()));
        Response response = ctx.next(request, responseSpec);
        Log.write(LOG_NAME, "%d %s".formatted(response.statusCode(), shortenBody(response.asString())));
        return response;
    }

    private String shortenBody(String body) {
        int bodyLimit = ConfigManager.getInstance().getCustomConfigSchema().logBodyLimit();
        if (body == null || body.length() <= bodyLimit) {
            return body;
        }
        return body.substring(0, bodyLimit) + "... (%d chars total)".formatted(body.length());
    }
}
