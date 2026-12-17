package contacts;

public class Contact {
    private int id;
    private String username;
    private int messageCount;

    public Contact(int id, String username){
        this.id = id;
        this.username = username;
        this.messageCount = 0;
    }
    public Contact(int id, String username, int messageCount){
        this.id = id;
        this.username = username;
        this.messageCount = messageCount;
    }

    public int getID()
    {
        return id;
    }

    public String getUsername()
    {
        return username;
    }

    public int getMessageCount()
    {
        return messageCount;

    }

    public void incrementMessageCount()
    {
        messageCount++;
    }

    @Override
    public String toString()
    {
        return "Contact ID: " + id + ", Username: " + username + ", Message Count: " + messageCount;
    }


}
