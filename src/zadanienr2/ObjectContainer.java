package zadanienr2;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class ObjectContainer<T> implements Serializable {

    //Bez uzycia struktur danych typu kolekcje, tablice, mapy czy zapisywania do pliku, nalezy stworzyc klase zadanienr2.ObjectContainer w taki sposob aby wykonal
    //sie ponizszy kod: (przyklad dla klasy Person (name, city, age) - ale ma dzialac dla dowolnej klasy)

    private static final long serialVersionUID = 1L;

    private transient final Predicate<T> acceptancePredicate;
    private T value;
    private ObjectContainer<T> next;

    public ObjectContainer(Predicate<T> acceptancePredicate) {
        this.acceptancePredicate = acceptancePredicate;
    }

    private ObjectContainer(Predicate<T> acceptancePredicate, T value, ObjectContainer<T> next) {
        this.acceptancePredicate = acceptancePredicate;
        this.value = value;
        this.next = next;
    }

    public boolean add(T obj) {
        if (!acceptancePredicate.test(obj)) {
            return false;
        }
        if (value == null) {
            this.value = obj;
            return true;
        }
        if (next == null) {
            next = new ObjectContainer<>(acceptancePredicate, obj, null);
            return true;
        }
        return next.add(obj);
    }

    public List<T> getWithFilter(Predicate<T> filter) {
        List<T> result = new ArrayList<>();
        fillList(result, filter);
        return result;
    }

    private void fillList(List<T> list, Predicate<T> filter) {
        if (value != null && filter.test(value)) {
            list.add(value);
        }
        if (next != null) next.fillList(list, filter);
    }

    public void removeIf(Predicate<T> filter) {
        if (value != null && filter.test(value)) {
            if (next != null) {
                this.value = next.value;
                this.next = next.next;
                next.removeIf(filter);
            } else {
                this.value = null;
                this.next = null;
            }
        } else if (next != null) {
            next.removeIf(filter);
        }
    }

    public void storeToFile(String fileName, Predicate<T> filter, Function<T, String> formatter) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            writeToFile(pw, filter, formatter);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void writeToFile(PrintWriter pw, Predicate<T> filter, Function<T, String> formatter) {
        if (value != null && filter.test(value)) {
            pw.println(formatter.apply(value));
        }
        if (next != null) next.writeToFile(pw, filter, formatter);
    }

    public void storeToFile(String fileName) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName))) {
            out.writeObject(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static <T> ObjectContainer<T> fromFile(String fileName) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileName))) {
            @SuppressWarnings("unchecked")
            ObjectContainer<T> container = (ObjectContainer<T>) in.readObject();
            return container;
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public String toString() {
        return (value != null ? value.toString() : "null") +
                (next != null ? " -> " + next.toString() : "");
    }
}