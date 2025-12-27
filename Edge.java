import java.util.Objects;

public class Edge<T> {

    public final T u;
    public final T v;

    public Edge(T u, T v) {
        this.u = u;
        this.v = v;
    }

    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Edge<?>)) return false;
        Edge<?> e = (Edge<?>) o;
        return Objects.equals(u, e.u) && Objects.equals(v, e.v);
    }

    public int hashCode() {
        return Objects.hash(u, v);
    }

    public String toString() {
        return u + " -> " + v;
    }
}
