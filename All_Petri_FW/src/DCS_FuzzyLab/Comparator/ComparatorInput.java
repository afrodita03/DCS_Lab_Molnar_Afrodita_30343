package DCS_FuzzyLab.Comparator;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

public class ComparatorInput {
	public static void main(String[] args) throws InterruptedException, IOException {
		
		File file = new File("D:\\AUT AN 4 SEM 1\\Distributed Control Systems\\Laboratory\\DCS_LabWork\\PetriInputData\\comparator.txt");
		Files.deleteIfExists(file.toPath());
		FileWriter fw = new FileWriter(file.getPath());
		Float f1, f2;

		for (int i = 0; i < 100; i++) {
			float angle = (float) (2 * Math.PI * i / 100);

			f1 = (float) Math.sin(angle);
			f2 = (float) Math.cos(angle);

			fw.write("P0:" + f1 + "F" + "," + "P1:" + f2 + "F\n");
		}

		fw.close();
		System.out.println("Done!");
	}
}
