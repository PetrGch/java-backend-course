package course.s1_7;

import java.io.IOException;

/** An adapter around an external payment API that throws checked IOExceptions. */
public class PaymentGatewayClient {

    /** Simulated low-level call: the vendor library throws a checked exception. */
    interface Transport {
        String post(String path, String body) throws IOException;
    }

    private final Transport transport;

    public PaymentGatewayClient(Transport transport) { this.transport = transport; }

    /**
     * Exception TRANSLATION: the caller works with bookings, not sockets, so an
     * IOException becomes a domain exception, and the original stays attached
     * as the cause for logs and debugging.
     */
    public String charge(String bookingId, String amount) {
        try {
            String response = transport.post("/charges", bookingId + ":" + amount);
            if (response.startsWith("DECLINED")) {
                throw new BookingException.PaymentDeclined(response.substring("DECLINED:".length()), null);
            }
            return response;
        } catch (IOException e) {
            throw new BookingException.PaymentDeclined("gateway unreachable", e);
        }
    }
}
