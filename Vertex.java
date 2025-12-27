import java.util.Objects;

public class Vertex {

    private String name;
    private int id;
    private static int idCounter = 0;

    public Vertex(String name){
        this.name = name;
        this.id = idCounter++;
    }

    public String toString(){
        return "(" + name + ": " + id + ")";
    }

    public boolean equals(Object o) {
        if(o == null) return false;
        if (this == o) return true; // same object given
        if (!(o instanceof Vertex)) return false; // different class object
        Vertex v = (Vertex) o;

        return id == v.id; // ID must be same
    }

    public int hashCode() {
        return Objects.hash(id);
    }


}