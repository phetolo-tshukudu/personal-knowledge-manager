import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class NoteGUI extends BorderPane {
    private ListView<Note> noteListView = new ListView<>();
    private TextField titleField = new TextField();
    private TextArea contentArea = new TextArea();
    private TextField searchField = new TextField();
    private NoteManager manager;
    private ObservableList<Note> noteObservableList;
    private Note currentNote = null; // Track current note being edited
    
    public NoteGUI() {
        // Initialize manager first
        manager = loadNotes();
        
        // Initialize observable list with all notes
        noteObservableList = FXCollections.observableArrayList(manager.getNotebyID());
        noteListView.setItems(noteObservableList);
        
        // Configure ListView to display note titles
        noteListView.setCellFactory(lv -> new ListCell<Note>() {
            @Override
            protected void updateItem(Note note, boolean empty) {
                super.updateItem(note, empty);
                if (empty || note == null) {
                    setText(null);
                } else {
                    String pinned = note.getMetaData().isPinned() ? "📌 " : "";
                    String title = note.getMetaData().getTitle();
                    if (title == null || title.isEmpty()) {
                        title = "Untitled Note";
                    }
                    setText(pinned + title);
                }
            }
        });
        
        // When a note is selected, show its content
        noteListView.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newNote) -> {
                if (newNote != null) {
                    displayNote(newNote);
                }
            });
        
        // Setup UI components
        setupUI();
        
        // Add initial selection if there are notes
        if (!noteObservableList.isEmpty()) {
            noteListView.getSelectionModel().selectFirst();
            displayNote(noteObservableList.get(0));
        } else {
            // If no notes exist, create a welcome note
            createWelcomeNote();
        }
        
        // Setup auto-save on typing
        setupAutoSave();
    }
    
    private NoteManager loadNotes() {
        NoteFileHandler loaded = NoteFileHandler.loadFromFile("NoteHistory.txt");
        if (loaded == null) {
            System.out.println("Failed to load notes, creating new manager.");
            return new NoteManager(); // Return new empty manager
        }
        return loaded; // NoteFileHandler extends NoteManager
    }
    
    private void setupUI() {
        // Create buttons
        Button addButton = new Button("➕ New Note");
        addButton.setOnAction(e -> createNewNote());
        
        Button saveButton = new Button("💾 Save");
        saveButton.setOnAction(e -> saveCurrentNote());
        
        Button deleteButton = new Button("🗑️ Delete");
        deleteButton.setOnAction(e -> deleteSelectedNote());
        
        Button pinButton = new Button("📌 Pin/Unpin");
        pinButton.setOnAction(e -> togglePinSelectedNote());
        
        // Search functionality
        searchField.setPromptText("Search notes...");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterNotes(newValue);
        });
        
        // Left panel - Notes list and controls
        VBox leftPanel = new VBox(10);
        leftPanel.setPadding(new Insets(15));
        leftPanel.setPrefWidth(300);
        
        leftPanel.getChildren().addAll(
            new Label("Search:"),
            searchField,
            new Label("Notes (" + noteObservableList.size() + "):"),
            noteListView,
            addButton,
            saveButton,
            deleteButton,
            pinButton
        );
        
        // Center panel - Note editor
        VBox centerPanel = new VBox(10);
        centerPanel.setPadding(new Insets(20));
        
        titleField.setPromptText("Note Title...");
        titleField.setFont(Font.font(20));
        
        contentArea.setPromptText("Write your note here...");
        contentArea.setWrapText(true);
        contentArea.setPrefRowCount(20); // Make it taller
        
        // Add tag functionality
        TextField tagField = new TextField();
        tagField.setPromptText("Add tags (comma separated)...");
        Button addTagButton = new Button("Add Tags");
        addTagButton.setOnAction(e -> addTagsToNote(tagField.getText()));
        
        centerPanel.getChildren().addAll(
            new Label("Title:"),
            titleField,
            new Label("Content:"),
            contentArea,
            new Label("Tags:"),
            tagField,
            addTagButton
        );
        
        // Set up the layout
        setLeft(leftPanel);
        setCenter(centerPanel);
        
        // Add a status bar at the bottom
        Label statusLabel = new Label("Ready");
        setBottom(statusLabel);
        BorderPane.setMargin(statusLabel, new Insets(5));
    }
    
    private void createWelcomeNote() {
        // Create a welcome note to help user get started
        
        MetaData meta = new MetaData("Welcome", 
        		"Start typing here...",LocalDateTime.now(),LocalDateTime.now(), new HashSet<>(),  false);
        Note welcomeNote = new Note("welcome_note", "Welcome to Notes App",meta);
        welcomeNote.setMetaData(meta);
        
        manager.addNote(welcomeNote);
        noteObservableList.add(welcomeNote);
        noteListView.getSelectionModel().select(welcomeNote);
        displayNote(welcomeNote);
        
        // Save immediately
        saveToFile();
    }
    
    private void createNewNote() {
        // Clear the editor
        titleField.clear();
        contentArea.clear();
        
        // Generate a unique ID
        String noteId = "note_" + System.currentTimeMillis();
        
        // Create a new note
        
        MetaData meta = new MetaData( "New Note", 
        		"New Note",LocalDateTime.now(),LocalDateTime.now(), new HashSet<>(),  false);
        Note newNote = new Note("New Note",  "New Note",meta);
        newNote.setMetaData(meta);
        newNote.setID(noteId);
        
        // Add to manager and observable list
        manager.addNote(newNote);
        noteObservableList.add(newNote);
        
        // Select the new note
        noteListView.getSelectionModel().select(newNote);
        currentNote = newNote;
        
        // Focus on title field
        titleField.requestFocus();
        
        // Save to file
        saveToFile();
        
        System.out.println("New note created: " + noteId);
    }
    
    private void saveCurrentNote() {
        if (currentNote != null) {
            // Update the note with current editor content
            currentNote.getMetaData().setTitle(titleField.getText());
            currentNote.getMetaData().setBody(contentArea.getText());
            
            // Update in manager
            manager.addNote(currentNote);
            
            // Refresh the list view
            int index = noteObservableList.indexOf(currentNote);
            if (index >= 0) {
                noteObservableList.set(index, currentNote);
            }
            
            // Save to file
            saveToFile();
            
            System.out.println("Note saved: " + currentNote.getMetaData().getTitle());
        } else {
            // If no current note but we have text, create a new one
            if (!titleField.getText().trim().isEmpty() || !contentArea.getText().trim().isEmpty()) {
                createNewNoteFromText();
            }
        }
    }
    
    private void createNewNoteFromText() {
        String noteId = "note_" + System.currentTimeMillis();
        MetaData meta = new MetaData( titleField.getText(), 
                contentArea.getText(),LocalDateTime.now(),LocalDateTime.now(), new HashSet<>(),  false);
        Note newNote = new Note(noteId,  contentArea.getText(),meta);
        
        newNote.setMetaData(meta);
        newNote.setID(noteId);
        
        manager.addNote(newNote);
        noteObservableList.add(newNote);
        noteListView.getSelectionModel().select(newNote);
        currentNote = newNote;
        
        saveToFile();
        System.out.println("Auto-created note from text: " + noteId);
    }
    
    private void deleteSelectedNote() {
        Note selectedNote = noteListView.getSelectionModel().getSelectedItem();
        if (selectedNote != null) {
            // Remove from manager
            manager.removeNote(selectedNote.getID());
            
            // Remove from observable list
            noteObservableList.remove(selectedNote);
            
            // Clear editor
            titleField.clear();
            contentArea.clear();
            currentNote = null;
            
            // If list is now empty, create a new note
            if (noteObservableList.isEmpty()) {
                createWelcomeNote();
            } else {
                // Select the first note
                noteListView.getSelectionModel().selectFirst();
            }
            
            // Save to file
            saveToFile();
            
            System.out.println("Note deleted: " + selectedNote.getMetaData().getTitle());
        }
    }
    
    private void togglePinSelectedNote() {
        Note selectedNote = noteListView.getSelectionModel().getSelectedItem();
        if (selectedNote != null) {
            boolean isPinned = selectedNote.getMetaData().isPinned();
            selectedNote.getMetaData().setPinned(!isPinned);
            
            // Update manager indices
            manager.addNote(selectedNote); // Re-add to update indices
            
            // Refresh the list view
            int index = noteObservableList.indexOf(selectedNote);
            if (index >= 0) {
                noteObservableList.set(index, selectedNote);
            }
            
            // Save to file
            saveToFile();
            
            System.out.println("Note " + (isPinned ? "unpinned" : "pinned") + ": " + 
                             selectedNote.getMetaData().getTitle());
        }
    }
    
    private void addTagsToNote(String tagsText) {
        if (currentNote != null && tagsText != null && !tagsText.trim().isEmpty()) {
            String[] tags = tagsText.split(",");
            for (String tag : tags) {
                String trimmedTag = tag.trim();
                if (!trimmedTag.isEmpty()) {
                    currentNote.getMetaData().getTag().add(trimmedTag);
                }
            }
            
            // Update in manager
            manager.addNote(currentNote);
            
            // Save to file
            saveToFile();
            
            System.out.println("Tags added to note: " + String.join(", ", tags));
        }
    }
    
    private void displayNote(Note note) {
        currentNote = note; // Set as current note
        if (note != null) {
            titleField.setText(note.getMetaData().getTitle());
            contentArea.setText(note.getMetaData().getBody());
        }
    }
    
    private void filterNotes(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            // Show all notes when search is empty
            noteObservableList.setAll(manager.getNotebyID());
        } else {
            // Search and filter
            List<Note> searchResults = manager.search(searchText);
            noteObservableList.setAll(searchResults);
            
            // Select first result if any
            if (!searchResults.isEmpty()) {
                noteListView.getSelectionModel().selectFirst();
            }
        }
    }
    
    private void setupAutoSave() {
        // Auto-save when user stops typing for 2 seconds
        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(
                javafx.util.Duration.seconds(2));
        
        titleField.textProperty().addListener((obs, oldVal, newVal) -> {
            pause.playFromStart();
        });
        
        contentArea.textProperty().addListener((obs, oldVal, newVal) -> {
            pause.playFromStart();
        });
        
        pause.setOnFinished(event -> {
            saveCurrentNote();
        });
    }
    
    private void saveToFile() {
        if (manager instanceof NoteFileHandler) {
            ((NoteFileHandler) manager).saveToFile("NoteHistory.txt");
        } else {
            // If manager is not a NoteFileHandler, wrap it
            NoteFileHandler fileHandler = new NoteFileHandler();
            // Copy all notes from current manager to fileHandler
            for (Note note : manager.getNotebyID()) {
                fileHandler.addNote(note);
            }
            fileHandler.saveToFile("NoteHistory.txt");
        }
    }
    
    // Getter for testing
    public NoteManager getManager() {
        return manager;
    }
}