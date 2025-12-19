package DCS_FuzzyLab.RoomHeatingSystem;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

public class WeatherInput_ex3 {
    public static void main(String[] args) throws InterruptedException, IOException {

        File orc = new File("C:\\PetriInputData\\ORC.txt");
        Files.deleteIfExists(orc.toPath());

        File RTC = new File("C:\\PetriInputData\\RTC.txt");
        Files.deleteIfExists(RTC.toPath());

        File HTC = new File("C:\\PetriInputData\\HTC.txt");
        Files.deleteIfExists(HTC.toPath());

        // Scenarios
        float extermeEvening[] = new float[] {
                -5.0F / 25, -6.0F / 25, -8.0F / 25, -10.0F / 25, -12.0F / 25,
                -13.0F / 25, -14.0F / 25, -16.0F / 25, -18.0F / 25,
                -22.0F / 25, -27.0F / 25
        };

        float roomReference = 24 / 25F;

        FileWriter fwORC = new FileWriter(orc.getPath());
        FileWriter fwRTC = new FileWriter(RTC.getPath());
        FileWriter fwHTC = new FileWriter(HTC.getPath());

        for (int i = 0; i < extermeEvening.length; i++) {
            fwORC.write("P0:" + extermeEvening[i] + "F\n"); // outsideTemp → ORC
            fwRTC.write("P1:" + roomReference + "F\n");    // roomTempRef
            // HTC waterTempRef vine din ORC → NU se mai scrie aici
        }

        fwORC.close();
        fwRTC.close();
        fwHTC.close();

        System.out.println("Done!");
    }
}
