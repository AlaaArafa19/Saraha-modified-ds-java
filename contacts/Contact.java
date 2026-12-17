//package DS.Saraha-modified-ds-java.contacts;

public class contact {
    private int id;
    private String username;
    private int messageCount;

    public contact(int id, String username){
        this.id = id;
        this.username = username;
        this.messageCount = 0;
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
