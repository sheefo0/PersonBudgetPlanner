package model;

public class ActionItem {
    private final String title;
    private final String message;
    private final boolean urgent;

    public ActionItem (String title, String message, boolean urgent) throws IllegalArgumentException {
        this.title = title;
        this.message = message;
        this.urgent = urgent;
    }

    public String getMessage() {
        return message;
    }

    public String getTitle() {
        return title;
    }

    public boolean isUrgent() {
        return urgent;
    }

}
