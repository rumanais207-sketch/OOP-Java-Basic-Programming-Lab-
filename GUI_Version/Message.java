/** A direct message between two users */
public class Message {
    private String from;
    private String to;
    private String text;
    private String time;

    public Message(String from, String to, String text, String time) {
        this.from = from;
        this.to = to;
        this.text = text;
        this.time = time;
    }

    public String getFrom() { return from; }
    public String getTo() { return to; }
    public String getText() { return text; }
    public String getTime() { return time; }

    /** One line of messages.txt */
    public String toRecord() { return String.join("|", from, to, time, text); }
}
