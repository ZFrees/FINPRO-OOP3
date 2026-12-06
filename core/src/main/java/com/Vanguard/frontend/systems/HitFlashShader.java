package com.Vanguard.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class HitFlashShader {
    private static ShaderProgram shader;

    private static final String VERT =
        "attribute vec4 a_position;\n" +
            "attribute vec4 a_color;\n" +
            "attribute vec2 a_texCoord0;\n" +
            "uniform mat4 u_projTrans;\n" +
            "varying vec4 v_color;\n" +
            "varying vec2 v_texCoords;\n" +
            "void main() {\n" +
            "    v_color = a_color;\n" +
            "    v_texCoords = a_texCoord0;\n" +
            "    gl_Position = u_projTrans * a_position;\n" +
            "}\n";

    private static final String FRAG = //I like your words magic man
        "#ifdef GL_ES\nprecision mediump float;\n#endif\n" +
            "varying vec4 v_color;\n" +
            "varying vec2 v_texCoords;\n" +
            "uniform sampler2D u_texture;\n" +
            "uniform float u_flash;\n" +
            "void main() {\n" +
            "    vec4 c = v_color * texture2D(u_texture, v_texCoords);\n" +
            "    gl_FragColor = vec4(mix(c.rgb, vec3(1.0), u_flash), c.a);\n" +
            "}\n";

    public static ShaderProgram get() {
        if (shader == null) {
            ShaderProgram.pedantic = false;
            shader = new ShaderProgram(VERT, FRAG);
            if (!shader.isCompiled()) {
                Gdx.app.error("HitFlashShader", shader.getLog());
                shader = null;
            }
        }
        return shader;
    }

    public static void dispose() {
        if (shader != null) { shader.dispose(); shader = null; }
    }
}
