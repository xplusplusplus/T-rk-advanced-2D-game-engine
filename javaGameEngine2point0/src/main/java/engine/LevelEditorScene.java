package engine;


import Renderer.Shader;
import Renderer.Texture;
import components.FontRenderer;
import components.SpriteRenderer;
import org.joml.Vector2f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.NVFloatBuffer;
import util.Time;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.glBindVertexArray;
import static org.lwjgl.opengl.GL30.glGenVertexArrays;

public class LevelEditorScene extends Scene{
    /*private String vertexShaderSrc="#version 330 core\n" +
            "layout (location=0) in vec3 aPos;\n" +
            "layout (location = 1) in vec4 aColor;\n" +
            "\n" +
            "out vec4 fColor;\n" +
            "\n" +
            "void main()\n" +
            "{\n" +
            "    fColor = aColor;\n" +
            "    gl_Position = vec4(aPos,1.0);\n" +
            "\n" +
            "}";*/

    /*private String fragmentShaderSrc="#version 330 core\n" +
            "\n" +
            "in vec4 fColor;\n" +
            "\n" +
            "out vec4 color;\n" +
            "\n" +
            "void main()\n" +
            "{\n" +
            "    color = fColor;\n" +
            "}";*/

    private int vaoID,vboID,eboID;

    private Shader defaultShader;
    private Texture testTexture;

    GameObject testObj;
    private boolean firstTime = false;

    private float[] vertexArray = {
            // position         // color                    // UV Coordinates
            100.5f, 0.5f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f,    1,0,    // Bottom right 0
            -0.5f, 100.5f, 0.0f, 0.0f, 1.0f, 0.0f, 1.0f,   0,1,    // Top left     1
            100.5f, 100.5f, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f,  1,0,    // Top right    2
            -0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 0.0f, 1.0f,    0,0     // Bottom left  3
    };

    private int[] elementArray = {
            2,1,0, // Top right triangle
            0,1,3  // bottom left triangle
    };

    @Override
    public void init() {
        System.out.println("creating test obj");
        this.testObj = new GameObject("test object");
        this.testObj.addComponent(new SpriteRenderer());
        this.testObj.addComponent(new FontRenderer());
        addGameObjectToScene(testObj);


        this.camera = new Camera(new Vector2f());
        defaultShader = new Shader("assets/shaders/default.glsl");
        defaultShader.compile();
        //this.testTexture = new Texture("assets/images/ben.png");



        // generate vao vbo ebo buffer objects send to gpu yupi
        vaoID = glGenVertexArrays(); // lego yapım kitabı
        glBindVertexArray(vaoID);    // aktif ediyoruz

        FloatBuffer vertexBuffer = BufferUtils.createFloatBuffer(vertexArray.length); // native memory çeviriyoruz
        vertexBuffer.put(vertexArray).flip();

        vboID = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER,vboID); // lego mazemeleri
        glBufferData(GL_ARRAY_BUFFER,vertexBuffer,GL_STATIC_DRAW); // nasıl type

        IntBuffer elementBuffer = BufferUtils.createIntBuffer(elementArray.length);
        elementBuffer.put(elementArray).flip();

        eboID = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER,eboID); // hangi sıra ile çizileceği
        glBufferData(GL_ELEMENT_ARRAY_BUFFER,elementBuffer,GL_STATIC_DRAW);

        //vertex attribute pointer
        int positionsSize = 3;
        int colorSize = 4;
        int uvSize = 2;
        int vertexSizeBytes = (positionsSize +colorSize+uvSize)*Float.BYTES;

        glVertexAttribPointer(0,positionsSize,GL_FLOAT,false,vertexSizeBytes,0); // aktif olan vbonun nasıl okunacağını vao kaydediyor
        glEnableVertexAttribArray(0);

        glVertexAttribPointer(1,colorSize,GL_FLOAT,false,vertexSizeBytes,positionsSize*Float.BYTES);
        glEnableVertexAttribArray(1);

        glVertexAttribPointer(2,uvSize,GL_FLOAT,false,vertexSizeBytes,(positionsSize+colorSize)*Float.BYTES);
        glEnableVertexAttribArray(2);


    }

    public LevelEditorScene(){

    }

    @Override
    public void update(float dt) {
        camera.position.x -= dt*50.0f;
        camera.position.y -= dt*20.0f;

        
        defaultShader.use();

        defaultShader.uploadTexture("TEX_Sampler",0);
        glActiveTexture(GL_TEXTURE0);
        //testTexture.bind();


        defaultShader.uploadMat4f("uProjection",camera.getProjectionMatrix());
        defaultShader.uploadMat4f("uView",camera.getViewMatrix());
        defaultShader.uploadFloat("uTime", Time.getTime());

        glBindVertexArray(vaoID);

        glEnableVertexAttribArray(0);
        glEnableVertexAttribArray(1);

        glDrawElements(GL_TRIANGLES,elementArray.length,GL_UNSIGNED_INT,0);

        //unBind everything
        glDisableVertexAttribArray(0);
        glDisableVertexAttribArray(1);

        glBindVertexArray(0);
        defaultShader.detach();
        if (!firstTime){
            System.out.println("creating test obj2");
            GameObject go = new GameObject("game test2");
            go.addComponent(new SpriteRenderer());
            addGameObjectToScene(go);
            firstTime = true;
        }


        for (GameObject go:this.gameObjects){
            go.update(dt);
        }
    }
}
