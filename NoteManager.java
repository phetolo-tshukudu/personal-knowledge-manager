import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class NoteManager {
	private Map<String, Note> notebyID;
	private Map<String, Set<String>> notebyTag;
	private Map<String,Set<String>> notebyTitle;
	private Map<String,Set<String>>noteByBody;
	private Set<String> pinnedNotes;
	
	public NoteManager() {
		notebyID = new HashMap<>();
		notebyTag = new HashMap<>();
		notebyTitle = new HashMap<>();
		noteByBody = new HashMap<>();
		pinnedNotes = new HashSet<>();
	}
	
	public void addNote(Note note) {
		notebyID.put(note.getID(), note);
		upgradeIndices(note);
	}
	
	private void upgradeIndices(Note note) {
		// TODO Auto-generated method stub
		String noteId = note.getID();
		
		for(String tag: note.getMetaData().getTag()) {
			notebyTag.computeIfAbsent(tag.toLowerCase(), k->new HashSet<>()).add(noteId);
			
		}
		
		indexText(note.getMetaData().getTitle(),notebyTitle,noteId);
		indexText(note.getMetaData().getBody(), noteByBody, noteId);
		
		if(note.getMetaData().isPinned()) {
			pinnedNotes.add(noteId);
		}else {
			pinnedNotes.remove(noteId);
		}
		
	}

	private void indexText(String text, Map<String, Set<String>> index, String noteId) {
		// TODO Auto-generated method stub
		if(text == null)return ;
		
		String[] words = text.toLowerCase().split("//w+");
		for(String word: words) {
			if(word.length()>2) {
				index.computeIfAbsent(word, k->new HashSet<>()).add(noteId);
			}
		}
	}

	public void DeleteNote(Note note) {
		
	}
	
	public List<Note> searchbyTag(String tag){
		Set<String> noteIds = notebyTag.getOrDefault(tag, Collections.emptySet());
		return noteIds.stream().map(notebyID::get).collect(Collectors.toList());
	}
	
	public List<Note> searchByTitle(String key){
		Set<String> noteIds = notebyTitle.getOrDefault(key.toLowerCase(), Collections.emptySet());
		return noteIds.stream().map(notebyID::get).collect(Collectors.toList());
	}
	
	public List<Note> searchByBody(String key){
		Set<String> noteIds = noteByBody.getOrDefault(key.toLowerCase(), Collections.emptySet());
		return noteIds.stream().map(notebyID::get).collect(Collectors.toList());
	}
	
	public List<Note> search(String key){
		Set<String> result = new HashSet<>();
		
		result.addAll(notebyTitle.getOrDefault(key.toLowerCase(), Collections.emptySet()));
		
		result.addAll(noteByBody.getOrDefault(key.toLowerCase(), Collections.emptySet()));
		
		result.addAll(notebyTag.getOrDefault(key.toLowerCase(), Collections.emptySet()));
		
		return result.stream().map(notebyID::get).collect(Collectors.toList());
	}
	
	public List<Note> getPinned(){
		return pinnedNotes.stream().map(notebyID::get).collect(Collectors.toList());
	}
	
	public void removeNote(String noteId) {
		Note note = notebyID.get(noteId);
		if(note!=null) {
			removeFromIndices(note);
		}
	}

	private void removeFromIndices(Note note) {
		// TODO Auto-generated method stub
		String noteId = note.getID();
		
		for(String tag: note.getMetaData().getTag()) {
			Set<String> noteWithtag = notebyTag.get(tag.toLowerCase());
			if(noteWithtag!=null) {
				noteWithtag.remove(noteId);
				if(noteWithtag.isEmpty()) {
					notebyTag.remove(tag.toLowerCase());
				}
			}
		}
		pinnedNotes.remove(noteId);
	}

	/**
	 * @return the notebyID
	 */
	public List<Note> getNotebyID() {
		
		return notebyID.values().stream().collect(Collectors.toList());
	}

	
	
}

