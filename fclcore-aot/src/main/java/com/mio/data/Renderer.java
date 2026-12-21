package com.mio.data;
public class Renderer {
    private final String id;
    private final String name;
    public Renderer() { this("angle", "ANGLE (Metal)"); }
    public Renderer(String id, String name) { this.id = id; this.name = name; }
    public String getId() { return id; }
    public String getName() { return name; }
}
