import java.time.LocalDateTime;
import java.util.Set;

public class MetaData {
	private String Title;
	private String Body;
	private LocalDateTime creation;
	private LocalDateTime lastModified;
	private Set<String> tags;
	private boolean pinned;
	
	
	public MetaData(String title, String body, LocalDateTime creation, LocalDateTime lastModified, Set<String> tags,
			boolean pinned) {
		super();
		Title = title;
		Body = body;
		this.creation = creation;
		this.lastModified = lastModified;
		this.tags = tags;
		this.pinned = pinned;
	}


	/**
	 * @return the title
	 */
	public String getTitle() {
		return Title;
	}


	/**
	 * @param title the title to set
	 */
	public void setTitle(String title) {
		Title = title;
	}


	/**
	 * @return the body
	 */
	public String getBody() {
		return Body;
	}


	/**
	 * @param body the body to set
	 */
	public void setBody(String body) {
		Body = body;
	}


	/**
	 * @return the creation
	 */
	public LocalDateTime getCreation() {
		return creation;
	}


	/**
	 * @param creation the creation to set
	 */
	public void setCreation(LocalDateTime creation) {
		this.creation = creation;
	}


	/**
	 * @return the lastModified
	 */
	public LocalDateTime getLastModified() {
		return lastModified;
	}


	/**
	 * @param lastModified the lastModified to set
	 */
	public void setLastModified(LocalDateTime lastModified) {
		this.lastModified = lastModified;
	}


	/**
	 * @return the tag
	 */
	public Set<String> getTag() {
		return tags;
	}


	/**
	 * @param tag the tag to set
	 */
	public void setTag(Set<String> tags) {
		this.tags = tags;
	}


	/**
	 * @return the pinned
	 */
	public boolean isPinned() {
		return pinned;
	}


	/**
	 * @param pinned the pinned to set
	 */
	public void setPinned(boolean pinned) {
		this.pinned = pinned;
	}
	
	
	
	
}
