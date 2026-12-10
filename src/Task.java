/**
 * Model data sederhana untuk satu tugas.
 */
public class Task {
    private final String title;
    private final String priority;
    private final boolean important;
    private boolean done;

    public Task(String title, String priority, boolean important) {
        this.title = title;
        this.priority = priority;
        this.important = important;
    }

    public String getTitle()      { return title; }
    public String getPriority()   { return priority; }
    public boolean isImportant()  { return important; }
    public boolean isDone()       { return done; }
    public void toggleDone()      { done = !done; }
}
