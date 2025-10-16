package zadanienr1;

import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        StringContainer st = new StringContainer("\\d{2}[-]\\d{3}", true);
        st.add("02-495");
        st.add("01-120");
        st.add("05-123");
        st.add("00-000");

        for (int i = 0; i < st.size(); i++) {
            System.out.println(st.get(i));
        }
        System.out.println();

        st.remove(0);
        st.remove("00-000");

        System.out.println("po usunieciu:");
        for (int i = 0; i < st.size(); i++) {
            System.out.println(st.get(i));
        }

        st.storeToFile("src/zadanienr1/postalCodes.txt");
        StringContainer fromFile = StringContainer.fromFile("src/zadanienr1/fromFile");
        System.out.println();

        System.out.println("Z pliku:");
        for (int i = 0; i < fromFile.size(); i++) {
            System.out.println(fromFile.get(i));
        }
        System.out.println();

        LocalDateTime before = LocalDateTime.now().minusMinutes(1);
        LocalDateTime after = LocalDateTime.now().plusMinutes(1);
        StringContainer between = st.getDataBetween(before, after);
        System.out.println("Miedzy datami:");
        for (int i = 0; i < between.size(); i++) {
            System.out.println(between.get(i));
        }
    }
}
