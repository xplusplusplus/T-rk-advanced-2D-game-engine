package Renderer;

import components.SpriteRenderer;
import engine.Window;
import org.joml.Vector4f;

import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL30.*;

public class RenderBatch {
        // vertex
    private final int POS_size = 2;
    private final int COLOR_size= 4;

    private final int POS_Offset = 0;
    private final int COLOR_Offset = POS_Offset+POS_size*Float.BYTES;

    private final int Vertex_size = 6;
    private final int Vertex_size_BYTES= Vertex_size*Float.BYTES;

    private SpriteRenderer sprites[];
    private int numSprites;
    private boolean hasRoom;
    private float[] vertices;

    private int vaoID,vboID;
    private int maxBatchSize;
    private Shader shader;

    public RenderBatch(int maxBatchSize){
        shader = new Shader("assets/shaders/default.glsl");
        shader.compile();
        this.sprites = new SpriteRenderer[maxBatchSize];
        this.maxBatchSize = maxBatchSize;

        // 4 vertices quads
        vertices = new float[maxBatchSize*4*Vertex_size];

        this.numSprites = 0;
        this.hasRoom = true;
    }

    public void addSprite(SpriteRenderer spr){
        // index and add renderobj

        int index = this.numSprites;
        this.sprites[index] = spr;
        this.numSprites++;

        // add properties to local vertices array
        loadVertexProperties(index);

        if (numSprites >= this.maxBatchSize){
            this.hasRoom = false;
        }

    }

    private void loadVertexProperties(int index){
        SpriteRenderer sprite = this.sprites[index];

        int offset = index *4*Vertex_size;

        Vector4f color = sprite.getColor();

        // *  *
        // *  *

        float xAdd = 1.0f;
        float yAdd = 1.0f;
        for (int i=0; i<4;i++){
            if (i==1){
                yAdd = 0.0f;
            }else if (i==2){
                xAdd = 0.0f;
            }else if (i==3){
                yAdd = 1.0f;
            }

            // load pos
            vertices[offset] = sprite.gameObject.transform.position.x + (xAdd*sprite.gameObject.transform.scale.x);
            vertices[offset+1] = sprite.gameObject.transform.position.y +(yAdd*sprite.gameObject.transform.scale.y);

            //load color
            vertices[offset +2] = color.x;
            vertices[offset +3] = color.y;
            vertices[offset +4] = color.z;
            vertices[offset +5] = color.w;

            offset += Vertex_size;
        }


    }

    public void start(){
        // generate and bind vertex array obj // lego yapım kitabı
        vaoID = glGenVertexArrays();
        glBindVertexArray(vaoID);



        // Allocate space for vertices
        vboID = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER,vboID);
        glBufferData(GL_ARRAY_BUFFER,vertices.length*Float.BYTES,GL_DYNAMIC_DRAW);

        //create and upload indices buffer
        int eboID=glGenBuffers();
        int[] indices = generateIndices();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER,eboID);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER,indices,GL_STATIC_DRAW);

        // buffer attribute pointers
        glVertexAttribPointer(0,POS_size,GL_FLOAT,false,Vertex_size_BYTES,POS_Offset);
        glEnableVertexAttribArray(0);

        glVertexAttribPointer(1,COLOR_size,GL_FLOAT,false,Vertex_size_BYTES,COLOR_Offset);
        glEnableVertexAttribArray(1);
    }

    private int[] generateIndices(){
        int[] elemets = new int[6*maxBatchSize];
        for (int i =0; i<maxBatchSize;i++){
            loadElementIndices(elemets,i);
        }

        return elemets;
    }

    public void render(){
        // for now we will rubuffer all data every frame
        glBindBuffer(GL_ARRAY_BUFFER,vboID);
        glBufferSubData(GL_ARRAY_BUFFER,0,vertices);

        // use shader
        shader.use();
        shader.uploadMat4f("uProjection", Window.getScene().camera().getProjectionMatrix());
        shader.uploadMat4f("uView",Window.getScene().camera().getViewMatrix());

        glBindVertexArray(vaoID);
        glEnableVertexAttribArray(0);
        glEnableVertexAttribArray(1);

        glDrawElements(GL_TRIANGLES,this.numSprites*6,GL_UNSIGNED_INT,0);

        glDisableVertexAttribArray(0);
        glDisableVertexAttribArray(1);
        glBindVertexArray(0);

        shader.detach();

    }

    private void loadElementIndices(int[] elements,int index){
        int offsetArrayIndex = 6*index;
        int offset = 4*index;
        // 3,2,0,0,2,1    7,6,4,4,6,5
        // Triangle 1
        elements[offsetArrayIndex] = offset+3;
        elements[offsetArrayIndex+1]= offset+2;
        elements[offsetArrayIndex+2]= offset+0;

        // Triangle 2
        elements[offsetArrayIndex+3] = offset+0;
        elements[offsetArrayIndex+4]= offset+2;
        elements[offsetArrayIndex+5]= offset+1;
    }

    public boolean hasRoom(){
        return  this.hasRoom;
    }



}
