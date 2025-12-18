import java.io.Serializable;

public class Note implements Serializable{

	
	private static final long serialVersionUID = 1L;
	private String ID;
	private String Content;
	private MetaData metaData;
	
	
	/**
	 * @param iD
	 * @param content
	 * @param metaData
	 */
	public Note(String iD, String content, MetaData metaData) {
		super();
		ID = iD;
		Content = content;
		this.metaData = metaData;
	}


	/**
	 * @return the iD
	 */
	public String getID() {
		return ID;
	}


	/**
	 * @param iD the iD to set
	 */
	public void setID(String iD) {
		ID = iD;
	}


	/**
	 * @return the content
	 */
	public String getContent() {
		return Content;
	}


	/**
	 * @param content the content to set
	 */
	public void setContent(String content) {
		Content = content;
	}


	/**
	 * @return the metaData
	 */
	public MetaData getMetaData() {
		return metaData;
	}


	/**
	 * @param metaData the metaData to set
	 */
	public void setMetaData(MetaData metaData) {
		this.metaData = metaData;
	}
	
	
	
	
}
