package com.ball.game.objects;

import java.util.concurrent.atomic.AtomicBoolean;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.ball.game.objects.utils.FSTM;
import com.ball.game.objects.utils.GameObject;
import com.ball.game.objects.utils.MagicType;
import com.ball.game.screens.BallGame;

public class Magic extends GameObject {

	// Shared: a Magic is respawned every few seconds, and loading the atlas per
	// instance uploaded a new texture each time that was never disposed.
	private static TextureAtlas textureAtlas;
	public AtomicBoolean isActive = new AtomicBoolean(false);
	private Color color;
	private MagicType magicType;
	private FSTM machine;
	private Sprite sprite;

	public Magic(float width, float height, MagicType magicType) {
		super(width, height);
		machine=new FSTM(FSTM.States.INVISIBLE);
		this.magicType=magicType;
		if (textureAtlas == null) {
			textureAtlas = new TextureAtlas(Gdx.files.internal("vivace.pack"));
		}
		switch (magicType) {
		case FAST:
			color = new Color(0.99f, 0.85f, 0.21f, 1f);
			sprite= getSprite("speed");
			break;
		case SLOW:
			color = new Color(0.51f, 0.83f, 0.98f, 1f);
			sprite= getSprite("freeze");
			break;
		case TELEPORT:
			color = new Color(0,0,0,1);
			sprite= getSprite("portal");
			break;
		default:
			color = new Color();
			break;
		}
	}

	public void doMagicOnBall(Ball ball) {
		//System.out.println("DOMAGIc");
		switch (magicType) {
		case FAST:
			ball.speedUP();
			break;
		case SLOW:
			ball.slowDown();
			break;
		case TELEPORT:
			ball.setRNDPosition();
			break;
		default:
			break;
		}
	}
	
	public void undoMagicOnBall(Ball ball) {
		//System.out.println("UndoMAGIc");
		switch (magicType) {
		case FAST:
			ball.slowDown();
			break;
		case SLOW:
			ball.speedUP();
			break;
		default:
			break;
		}
	}


	public Color getColor() {
		return color;
	}

    public Sprite getSprite(){
        return sprite;
    }

	public void setColor(Color color) {
		this.color = color;
	}
	
	// Draws into a batch the caller has already begun. This used to allocate its own
	// SpriteBatch every frame — and did so inside an active ShapeRenderer block, which
	// is not a valid way to interleave the two batchers.
	public static void drawMagic(BallGame ballGame, SpriteBatch batch) {
		Magic magic = ballGame.magic;
		if (magic.isActive.get()) {
			magic.sprite.setPosition(magic.getX(), magic.getY());
			magic.sprite.draw(batch);
		}
	}
	
	public boolean isInState(FSTM.States state){
		return machine.getCurrentState().equals(state);
	} 
	
	public void transition(FSTM.States state){
		machine.transitionTo(state);
	}

	public Sprite getSprite(String name){
		Sprite sprite= new Sprite(textureAtlas.findRegion(name));
	    sprite.scale(-0.1f);
        return sprite;
    }
	


}
