package Renderer;

import components.SpriteRenderer;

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
        glVertexAttribPointer(0,POS_size,GL_FLOAT,);
    }


}
