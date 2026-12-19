package course.s1_7;

/** The shape of an error response, modeled on RFC 9457 "problem details". */
public record ApiError(int status, String title, String detail, String code) {

    /** Translate any exception that reaches the API boundary into a response body. */
    public static ApiError from(Throwable t) {
        if (t instanceof BookingException e) {
            return switch (e) {                       // exhaustive: BookingException is sealed
                case BookingException.SlotUnavailable s -> new ApiError(409, "Conflict", s.getMessage(), s.code());
                case BookingException.NotFound n -> new ApiError(404, "Not Found", n.getMessage(), n.code());
                case BookingException.PaymentDeclined p -> new ApiError(402, "Payment Required", p.getMessage(), p.code());
            };
        }
        if (t instanceof IllegalArgumentException) {
            return new ApiError(400, "Bad Request", t.getMessage(), "INVALID_REQUEST");
        }
        // Unknown failure: log it with the stack trace on the server, show nothing internal to the client.
        return new ApiError(500, "Internal Server Error", "Unexpected error", "INTERNAL");
    }
}
