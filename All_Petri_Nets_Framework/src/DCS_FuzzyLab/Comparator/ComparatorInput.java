package DCS_FuzzyLab.Comparator;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

public class ComparatorInput {
	public static void main(String[] args) throws InterruptedException, IOException {
		
		File file = new File("comparator.txt");
		Files.deleteIfExists(file.toPath());
		FileWriter fw = new FileWriter(file.getPath());
		Float f1, f2;
		for (int i = 0; i < 200; i++) {
			float t = (float)i / 20.0f;          // time parameter
			f1 = (float)Math.sin(t);             // P0 = sin(t)
			f2 = (float)Math.cos(t);             // P1 = cos(t)

			// keep values inside [-1,1] already
			fw.write("P0:" + f1 + "F" + "," + "P1:" + f2 + "F\n");
		}
		fw.close();
		System.out.println("Done!");
	}
}
