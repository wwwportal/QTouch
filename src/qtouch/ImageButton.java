package qtouch;

import java.awt.Image;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.ImageIcon;
import javax.swing.JButton;

/**
 * ImageButton is a custom button class that resizes
 * the button images based on the size of the button
 * while maintaining aspect ratio
 */
public class ImageButton extends JButton{
	
	/** Serialization identifier. */
	private static final long serialVersionUID = 8508803502524851687L;
	
	/** Image to be painted inside this button. */
	private Image image;
	/** Path to the image file. */
	private String path;

	/** Flag indicating whether hover effects are enabled. */
	private boolean hoverEnabled = false;
	/** Flag indicating whether the mouse is currently hovering over the button. */
	private boolean hovering = false;

	/**
	 * Enables or disables hover effects for this button.
	 * @param enabled true to enable hover effects, false to disable
	 */
	public void setHoverEnabled(boolean enabled) {
	    this.hoverEnabled = enabled;
	    if (!enabled) {
	        this.hovering = false;
	        repaint();
	    }
	}

	/**
	 * Checks if hover effects are enabled.
	 * @return true if hover is enabled, false otherwise
	 */
	public boolean isHoverEnabled() {
		return hoverEnabled;
	}

    /**
     * Creates an ImageButton that displays the given image.
     *
     * @param imagePath the path to the image file; the image will be scaled to fill the button
     */
    public ImageButton(String imagePath) {
    	this.path = imagePath;
		ImageIcon icon = new ImageIcon(imagePath);
		this.image = icon.getImage();
        setContentAreaFilled(false);
        setBorderPainted(false);
    }

	/**
	 * Processes mouse events to track hover state for visual effects.
	 * @param e the mouse event
	 */
    @Override
    protected void processMouseEvent(java.awt.event.MouseEvent e) {
        super.processMouseEvent(e);
        if (!hoverEnabled || !isEnabled()) return;
        int id = e.getID();
        if (id == java.awt.event.MouseEvent.MOUSE_ENTERED) {
            hovering = true; repaint();
        } else if (id == java.awt.event.MouseEvent.MOUSE_EXITED) {
            hovering = false; repaint();
        }
    }

	/**
	 * Changes the image displayed by this button.
	 * @param path the path to the new image
	 */
    public void setImage(String path) {
    	this.path = path;
		ImageIcon icon = new ImageIcon(path);
		this.image = icon.getImage();
    }

	/**
	 * Gets the path to the current image.
	 * @return the image file path
	 */
    public String getImagePath() {
    	return path;
    }

    /**
     * Paints this component, then draws the image scaled to fit
     * within the component while maintaining aspect ratio.
     *
     * @param g the graphics context to use for painting
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image == null) return;
        
        Graphics2D g2d = (Graphics2D) g.create();
        
        // Enable anti-aliasing for better image quality
        g2d.setRenderingHint(
        	RenderingHints.KEY_INTERPOLATION, 
            RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, 
                            RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                            RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (hoverEnabled && hovering && isEnabled()) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                 RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(new Color(0, 0, 0, 40)); // soft tint overlay
            g2d.fillRect(0, 0, getWidth(), getHeight());
            g2d.setStroke(new BasicStroke(2f));
            g2d.setColor(new Color(0, 120, 215, 180)); // focus border
            g2d.drawRect(1, 1, getWidth() - 3, getHeight() - 3);
        }
        
        int buttonWidth = getWidth();
        int buttonHeight = getHeight();
        int imgWidth = image.getWidth(this);
        int imgHeight = image.getHeight(this);
        
        // Dispose of the image if the size is invalid
        if (imgWidth <= 0 || imgHeight <= 0) {
            g2d.dispose();
            return;
        }
        
        // Calculate scaling to fit within button while maintaining aspect ratio
        double scaleX = (double) buttonWidth / imgWidth;
        double scaleY = (double) buttonHeight / imgHeight;
        double scale = Math.min(scaleX, scaleY);
        
        int scaledWidth = (int) (imgWidth * scale);
        int scaledHeight = (int) (imgHeight * scale);
        
        // Center the image
        int x = (buttonWidth - scaledWidth) / 2;
        int y = (buttonHeight - scaledHeight) / 2;
        
        g2d.drawImage(image, x, y, scaledWidth, scaledHeight, this);
        g2d.dispose();
    }
}