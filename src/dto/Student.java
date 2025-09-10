package dto;

import java.io.Serializable;

public class Student implements Serializable {
    private String id;
    private String name;
    private String className;
    private String email;
    private String hometown;

    public Student(String id, String name, String className, String email, String hometown) {
        this.id = id;
        this.name = name;
        this.className = className;
        this.email = email;
        this.hometown = hometown;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getClassName() { return className; }
    public String getEmail() { return email; }
    public String getHometown() { return hometown; }
}
