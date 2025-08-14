package engine;

import org.lwjgl.Version;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import util.Time;


import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.glClear;
import static org.lwjgl.opengl.GL11C.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL11C.glClearColor;
import static org.lwjgl.system.MemoryUtil.NULL;

public class Window {
    private int width,height;
    private String title;
    private long glfwWindow; // memory adres

    private static Window window=null;
    public float r,g,b,a;

    private static Scene currentScene;

    private Window(){
        this.width = 1920;
        this.height = 1080;
        this.title= "Game Engine 2point0";
        r = 1;
        b = 1;
        g = 1;
        a = 1;
    }
    public static void changeScene(int newScene){
        switch (newScene){
            case 0:
                currentScene = new LevelEditorScene();
                currentScene.init();
                currentScene.start();
                break;
            case 1:
                currentScene = new LevelScene();
                currentScene.init();
                currentScene.start();
                break;
            default:
                assert false: "unknown scene"+newScene+"";
                break;
        }
    }

    public static Scene getScene(){
        return get().currentScene;
    }

    public static Window get(){
        if (Window.window==null)
                Window.window = new Window();
        return Window.window;
    }

    public void run(){
        System.out.println("LWJGL"+ Version.getVersion());

        init();
        loop();

        glfwFreeCallbacks(glfwWindow);
        glfwDestroyWindow(glfwWindow);

        glfwTerminate();
        glfwSetErrorCallback(null).free();
    }

    public void init(){
        GLFWErrorCallback.createPrint(System.err).set();

        //init GLFW
        if (!glfwInit()){
            throw new IllegalStateException("Unable to init glfw");
        }
        //Config GLFW
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE,GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE,GLFW_TRUE);
        glfwWindowHint(GLFW_MAXIMIZED,GLFW_TRUE);
        // Create Window

        glfwWindow = glfwCreateWindow(this.width,this.height,this.title,NULL,NULL);
        if (glfwWindow == NULL){
            throw new IllegalStateException("Failed to create the glfw window");
        }

        glfwSetCursorPosCallback(glfwWindow,MouseListener::MousePositionCallback);
        glfwSetMouseButtonCallback(glfwWindow,MouseListener::mouseButtonCallBack);
        glfwSetScrollCallback(glfwWindow,MouseListener::mouseScrollCallback);
        glfwSetKeyCallback(glfwWindow,KeyListener::keyCallback);

        glfwMakeContextCurrent(glfwWindow); // oluşturulan windowu, main window yapar
        glfwSwapInterval(1);// Enable v-sync

        glfwShowWindow(glfwWindow);

        GL.createCapabilities(); // opengl java funlarını anlamasını sağlar

        Window.changeScene(0);
    }
    public void loop(){
        float beginTime = Time.getTime();
        float endTime;
        float dt = -1.0f;

        while (!glfwWindowShouldClose(glfwWindow)){
            glfwPollEvents();

            glClearColor(r,g,b,a);
            glClear(GL_COLOR_BUFFER_BIT);

            if (dt>=0)
                currentScene.update(dt);




            glfwSwapBuffers(glfwWindow);
            endTime = Time.getTime();
            dt = endTime-beginTime;
            beginTime = endTime;
        }
    }
}
