package Renderer;


import org.lwjgl.BufferUtils;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.stb.STBImage.*;

public class Texture {
    private String filepath;
    private int texID;
    public Texture(String filepath){
        this.filepath = filepath;

        texID = glGenTextures();
        glBindTexture(GL_TEXTURE_2D,texID);

        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_S,GL_REPEAT);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_T,GL_REPEAT);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);

        IntBuffer width = BufferUtils.createIntBuffer(1);
        IntBuffer height = BufferUtils.createIntBuffer(1);
        IntBuffer channels = BufferUtils.createIntBuffer(1);
        ByteBuffer image = stbi_load(this.filepath,width,height,channels,0);



        if (image != null){
            int format = channels.get(0) == 4 ? GL_RGBA : GL_RGB;
            glTexImage2D(GL_TEXTURE_2D,0,format,width.get(0),height.get(0),0,GL_RGBA,GL_UNSIGNED_BYTE,image);
        }else {
            stbi_failure_reason();
            assert false: "Error:(Texture) could not load image "+filepath+"";
        }

        stbi_image_free(image);
    }

    public void bind(){
        glBindTexture(GL_TEXTURE_2D,texID);
    }

    public void unbind(){
        glBindTexture(GL_TEXTURE_2D,0);
    }
}
