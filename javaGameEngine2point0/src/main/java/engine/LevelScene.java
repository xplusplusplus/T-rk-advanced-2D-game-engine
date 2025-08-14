package engine;

import java.awt.event.KeyEvent;

public class LevelScene extends Scene{

    public LevelScene(){
        System.out.println("Instide level scene");


    }


    @Override
    public void update(float dt) {

        if (KeyListener.isKeyPressed(KeyEvent.VK_E)){
            Window.changeScene(0);
        }
    }
}
