package qtouch;

import java.awt.GridBagConstraints;
import java.awt.Insets;

/**
 * Fluent builder class for creating GridBagConstraints with a chainable API.
 * Simplifies layout management by providing method chaining for constraint configuration.
 * <p>
 * Example usage:
 * <pre>
 * panel.add(component, GBC.at(0, 0).w(1, 0.5).fill(GridBagConstraints.BOTH).insets(4, 4, 4, 4));
 * </pre>
 *
 * @author Yassine Amraoui
 * @version 1.0
 */
public final class GBC extends GridBagConstraints {
	/** Serialization identifier. */
	private static final long serialVersionUID = -8034639377302526902L;

	/**
	 * Private constructor to create a GBC with grid position.
	 * Sets default fill to BOTH and weights to 1.
	 * @param x the grid x position
	 * @param y the grid y position
	 */
	private GBC(int x, int y) {
		this.gridx=x;
		this.gridy=y;
		this.fill=BOTH;
		this.weightx=1;
		this.weighty=1;
	}

	/**
	 * Creates a new GBC at the specified grid position.
	 * @param x the grid x position
	 * @param y the grid y position
	 * @return a new GBC instance
	 */
	public static GBC at(int x, int y) {
		return new GBC(x, y);
	}

	/**
	 * Sets the weight values for resizing behavior.
	 * @param wx the horizontal weight
	 * @param wy the vertical weight
	 * @return this GBC instance for chaining
	 */
	public GBC w(double wx, double wy) {
		this.weightx=wx;
		this.weighty=wy;
		return this;
	}

	/**
	 * Sets the fill constraint.
	 * @param f the fill value (e.g., GridBagConstraints.BOTH, HORIZONTAL, VERTICAL, NONE)
	 * @return this GBC instance for chaining
	 */
	public GBC fill(int f) {
		this.fill=f;
		return this;
	}

	/**
	 * Sets the grid span (width and height in cells).
	 * @param gw the grid width
	 * @param gh the grid height
	 * @return this GBC instance for chaining
	 */
	public GBC span(int gw, int gh) {
		this.gridwidth=gw;
		this.gridheight=gh;
		return this;
	}

	/**
	 * Sets the anchor position for components smaller than their display area.
	 * @param a the anchor value (e.g., GridBagConstraints.CENTER, NORTH, SOUTH, etc.)
	 * @return this GBC instance for chaining
	 */
	public GBC anchor(int a) {
		this.anchor=a;
		return this;
	}

	/**
	 * Sets the insets (padding) around the component.
	 * @param t top inset
	 * @param l left inset
	 * @param b bottom inset
	 * @param r right inset
	 * @return this GBC instance for chaining
	 */
	public GBC insets(int t,int l,int b,int r) {
		this.insets=new Insets(t,l,b,r);
		return this;
	}
}

