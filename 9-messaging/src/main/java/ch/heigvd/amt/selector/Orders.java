package ch.heigvd.amt.selector;

import jakarta.jms.JMSContext;

/** Un producteur qui décrit ses messages, et un consommateur qui choisit les siens. */
public class Orders {
    private final JMSContext context;

    public Orders(JMSContext context) {
        this.context = context;
    }

    public void send(String text, int amount) {
        var queue = context.createQueue("orders");
        context.createProducer()
                .setProperty("type", "order")
                .setProperty("amount", amount)
                .send(queue, text);
    }

    /** La prochaine commande de plus de 100 francs, ou null s'il n'y en a pas. */
    public String receiveLarge() {
        var queue = context.createQueue("orders");
        try (var consumer = context.createConsumer(
                queue, "type = 'order' AND amount > 100")) {
            return consumer.receiveBody(String.class, 500);
        }
    }
}
