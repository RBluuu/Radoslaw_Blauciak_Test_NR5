package zadanienr1;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class StringContainer {

    private final Pattern pattern;
    private final boolean noDuplicates;
    private Node head;
    private int size = 0;

        private static class Node {
            String value;
            LocalDateTime added;
            Node next;

            Node(String value, LocalDateTime added) {
                this.value = value;
                this.added = added;
            }
        }

        public StringContainer(String regex) {
            this(regex, false);
        }

        public StringContainer(String regex, boolean noDuplicates) {
            try {
                this.pattern = Pattern.compile(regex);
            } catch (PatternSyntaxException e) {
                throw new InvalidStringContainerPatternException(regex);
            }
            this.noDuplicates = noDuplicates;
        }

        public void add(String value) {
            Matcher m = pattern.matcher(value);
            if (!m.matches()) {
                throw new InvalidStringContainerValueException(value);
            }

            if (noDuplicates && contains(value)) {
                throw new DuplicatedElementOnListException(value);
            }

            Node newNode = new Node(value, LocalDateTime.now());
            if (head == null) {
                head = newNode;
            } else {
                Node current = head;
                while (current.next != null) {
                    current = current.next;
                }
                current.next = newNode;
            }
            size++;
        }

        private boolean contains(String value) {
            Node current = head;
            while (current != null) {
                if (current.value.equals(value)) return true;
                current = current.next;
            }
            return false;
        }

        public String get(int index) {
            if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
            Node current = head;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
            return current.value;
        }

        public int size() {
            return size;
        }

        public void remove(int index) {
            if (index < 0 || index >= size) throw new IndexOutOfBoundsException();

            if (index == 0) {
                head = head.next;
            } else {
                Node prev = head;
                for (int i = 0; i < index - 1; i++) {
                    prev = prev.next;
                }
                prev.next = prev.next.next;
            }
            size--;
        }

        public void remove(String value) {
            if (head == null) return;

            if (head.value.equals(value)) {
                head = head.next;
                size--;
                return;
            }

            Node prev = head;
            Node current = head.next;

            while (current != null) {
                if (current.value.equals(value)) {
                    prev.next = current.next;
                    size--;
                    return;
                }
                prev = current;
                current = current.next;
            }
        }

        public StringContainer getDataBetween(LocalDateTime from, LocalDateTime to) {
            StringContainer result = new StringContainer(this.pattern.pattern(), this.noDuplicates);
            Node current = head;
            while (current != null) {
                boolean afterFrom = (from == null || !current.added.isBefore(from));
                boolean beforeTo = (to == null || !current.added.isAfter(to));
                if (afterFrom && beforeTo) {
                    result.add(current.value);
                }
                current = current.next;
            }
            return result;
        }


        public void storeToFile(String fileName) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
                writer.println(pattern.pattern());
                writer.println(noDuplicates);
                Node current = head;
                DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
                while (current != null) {
                    writer.println(current.value);
                    writer.println(current.added.format(fmt));
                    current = current.next;
                }
            } catch (IOException e) {
                throw new RuntimeException("Blad zapisu do pliku: " + e.getMessage());
            }
        }

        public static StringContainer fromFile(String fileName) {
            try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
                String pattern = reader.readLine();
                boolean noDup = Boolean.parseBoolean(reader.readLine());
                StringContainer sc = new StringContainer(pattern, noDup);
                String line;
                DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

                while ((line = reader.readLine()) != null) {
                    String value = line;
                    String dateLine = reader.readLine();
                    LocalDateTime dt = LocalDateTime.parse(dateLine, fmt);
                    Node newNode = new Node(value, dt);
                    if (sc.head == null) {
                        sc.head = newNode;
                    } else {
                        Node cur = sc.head;
                        while (cur.next != null) cur = cur.next;
                        cur.next = newNode;
                    }
                    sc.size++;
                }
                return sc;
            } catch (IOException e) {
                throw new RuntimeException("Blad odczytu z pliku: " + e.getMessage());
            }
        }

        public static class InvalidStringContainerPatternException extends RuntimeException {
            public InvalidStringContainerPatternException(String badPattern) {
                super("Niepoprawny pattern: " + badPattern);
            }
        }

        public static class InvalidStringContainerValueException extends RuntimeException {
            public InvalidStringContainerValueException(String badValue) {
                super("Niepoprawna wartość: " + badValue);
            }
        }

        public static class DuplicatedElementOnListException extends RuntimeException {
            public DuplicatedElementOnListException(String value) {
                super("Zduplikowany element: " + value);
            }
        }
    }