public abstract class ServiceEntity {
    private String id;
    private String title;

    public ServiceEntity(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }

    public void setTitle(String title) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title;
        }
    }

    public abstract void displayInfo();
}
