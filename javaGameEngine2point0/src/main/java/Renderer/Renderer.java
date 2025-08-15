package Renderer;

import components.SpriteRenderer;
import engine.GameObject;

import java.util.ArrayList;
import java.util.List;

public class Renderer {
    private final int max_batch_size = 1000;
    private List<RenderBatch> batches;

    public Renderer(){
        this.batches = new ArrayList<>();
    }

    public void add(GameObject go){
        SpriteRenderer spr = go.getComponent(SpriteRenderer.class);
        if(spr != null){
            add(spr);
        }
    }

    private void add(SpriteRenderer Sprite){
        boolean added = false;
        for (RenderBatch batch : batches){
            if (batch.hasRoom()){
                batch.addSprite(Sprite);
                added = true;
                break;
            }
        }

        if (!added){
            RenderBatch newBatch = new RenderBatch((max_batch_size));
            newBatch.start();
            batches.add(newBatch);
            newBatch.addSprite(Sprite);
        }
    }

    public void render(){
        for (RenderBatch batch:batches ){
            batch.render();
        }
    }
}
