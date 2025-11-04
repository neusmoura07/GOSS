package auctionsniper;

public class MessageProcessor {
    private final MessageUnpacker unpacker;
    private final AuditTrail auditor;
    private final MessageDispatcher dispatcher;

    public MessageProcessor(MessageUnpacker unpacker,
                            AuditTrail auditor,
                            MessageDispatcher dispatcher) {
        this.unpacker = unpacker;
        this.auditor = auditor;
        this.dispatcher = dispatcher;
    }

    public void onMessage(Message rawMessage) {
        UnpackedMessage unpacked = unpacker.unpack(rawMessage);
        auditor.recordReceiptOf(unpacked);
        dispatcher.dispatch(unpacked);
    }
}

