import java.io.*;
import java.nio.file.*;

public class NoteFileHandler extends NoteManager implements Serializable {

    private static final long serialVersionUID = 1L;
    
    // Make sure data directory exists
    static {
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs(); // Create directory if it doesn't exist
        }
    }
    
    public void saveToFile(String fileName) {
        File file = new File("data/" + fileName);
        
        // Create parent directories if they don't exist
        file.getParentFile().mkdirs();
        
        // Use temporary file to prevent corruption
        File tempFile = new File("data/" + fileName + ".tmp");
        
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(tempFile))) {
            oos.writeObject(this);
            oos.flush();
            
            // Replace original file with temp file
            if (file.exists()) {
                file.delete();
            }
            tempFile.renameTo(file);
            
            System.out.println("Successfully saved to: " + file.getAbsolutePath());
            
        } catch (IOException e) {
            System.err.println("Error saving to file: " + e.getMessage());
            e.printStackTrace();
            // Delete temp file if it exists
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }
    
    public static NoteFileHandler loadFromFile(String fileName) {
        File file = new File("data/" + fileName);
        
        // Check if file exists
        if (!file.exists()) {
            System.out.println("No saved file found. Creating new NoteManager.");
            return new NoteFileHandler();
        }
        
        // Check if file is empty
        if (file.length() == 0) {
            System.err.println("File is empty: " + file.getAbsolutePath());
            // Delete the empty file
            file.delete();
            return new NoteFileHandler();
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            
            Object obj = ois.readObject();
            if (obj instanceof NoteFileHandler) {
                System.out.println("Successfully loaded from: " + file.getAbsolutePath());
                return (NoteFileHandler) obj;
            } else {
                System.err.println("File contains wrong object type");
                return new NoteFileHandler();
            }
            
        } catch (EOFException e) {
            System.err.println("File is corrupted or empty (EOF): " + file.getAbsolutePath());
            // Delete corrupted file
            file.delete();
            return new NoteFileHandler();
        } catch (IOException e) {
            System.err.println("IO Error reading file: " + e.getMessage());
            return new NoteFileHandler();
        } catch (ClassNotFoundException e) {
            System.err.println("Class not found - data format changed: " + e.getMessage());
            return new NoteFileHandler();
        }
    }
    
    
}