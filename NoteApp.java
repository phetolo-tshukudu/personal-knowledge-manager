import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class NoteApp extends Application {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		launch(args);
	}

	@Override
	public void start(Stage primaryStage) throws Exception {
		// TODO Auto-generated method stub
		primaryStage.setTitle("Personal Knowledge Note Application - Interface Window");
		
		NoteGUI gui = new NoteGUI();
		Scene scene = new Scene(gui,800,600);
		primaryStage.setScene(scene);
		primaryStage.show();
		
	}

}
