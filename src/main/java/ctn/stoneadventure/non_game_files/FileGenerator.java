package ctn.stoneadventure.non_game_files;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class FileGenerator {
	private final String modId;

	public FileGenerator(String modId) {
		this.modId = modId;
	}

	public static void main(String[] args) {
		FileGenerator generator = new FileGenerator(SA_ID);
		generator.generate();
	}

	public void generate() {
	}

	public void generateFiles(String name) {
		generateFiles(name, 5);
	}

	public void generateFiles(String name, int count) {
		for (int i = 1; i <= count; i++) {
			generateFile("src/main/resources/assets/" + this.modId + "/textures/block/" + name, "v" + i);
		}
	}

	public void generateFile(String directoryPath, String fileName) {
		Path dirPath = Paths.get(directoryPath);
		Path filePath = dirPath.resolve(fileName + ".png");

		try {
			if (!Files.exists(dirPath)) {
				Files.createDirectories(dirPath);
			}

			if (Files.exists(filePath)) {
				System.out.println("The file already exists, skip writing: " + filePath);
				return;
			}

			try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()))) {
				writer.write("");
			}

			System.out.println("Successfully generated file: " + filePath);
		} catch (IOException e) {
			System.err.println("Failed to generate file: " + filePath);
			e.printStackTrace();
		}
	}
}
