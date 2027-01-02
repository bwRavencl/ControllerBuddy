/*
 * Copyright (C) 2018 Matteo Hausner
 *
 * This program is free software: you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later
 * version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 *
 * You should have received a copy of the GNU General Public License along with
 * this program. If not, see <https://www.gnu.org/licenses/>.
 */

package de.bwravencl.controllerbuddy.gui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.ui.FlatButtonUI;
import com.formdev.flatlaf.ui.FlatUIUtils;
import de.bwravencl.controllerbuddy.Main;
import de.bwravencl.controllerbuddy.input.ControllerComponent;
import de.bwravencl.controllerbuddy.input.ControllerComponent.ControllerComponentType;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.TexturePaint;
import java.awt.Transparency;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.text.MessageFormat;
import java.util.Objects;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.OverlayLayout;
import javax.swing.UIManager;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLGamepad;

/// A scroll pane that displays a visual representation of a gamepad's controls
/// as interactive buttons.
///
/// Each button corresponds to a controller component (axis, button, or D-pad
/// direction) and opens an assignment editor dialog when clicked. The layout
/// mimics a physical gamepad, with sticks, triggers, bumpers, and face buttons
/// placed in their conventional positions.
final class AssignmentsScrollPane extends JScrollPane {

	/// Height in pixels used for all component buttons.
	private static final int BUTTON_HEIGHT = 50;

	@Serial
	private static final long serialVersionUID = -4096911611882875787L;

	/// The panel that holds the arranged controller component buttons.
	private final JPanel assignmentsPanel = new JPanel();

	/// The main application instance.
	@SuppressWarnings({ "serial", "RedundantSuppression" })
	private final MainFrame mainFrame;

	/// Creates an [AssignmentsScrollPane] with buttons arranged in a grid to
	/// resemble a gamepad layout.
	///
	/// @param mainFrame the main frame instance
	AssignmentsScrollPane(final MainFrame mainFrame) {
		this.mainFrame = mainFrame;

		GuiUtils.removeArc(this);

		assignmentsPanel.setLayout(new GridBagLayout());
		assignmentsPanel.setOpaque(false);

		final var constraints = new GridBagConstraints();
		constraints.insets = new Insets(4, 0, 4, 0);
		constraints.weightx = 2d;
		constraints.weighty = 0d;

		constraints.gridx = 0;
		constraints.gridy = 0;
		assignmentsPanel
				.add(createComponentButton(Main.strings.getString("LEFT_TRIGGER"), new ControllerComponent(mainFrame,
						ControllerComponentType.AXIS, SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER)), constraints);

		constraints.gridx = 4;
		constraints.gridy = 0;
		assignmentsPanel
				.add(createComponentButton(Main.strings.getString("RIGHT_TRIGGER"), new ControllerComponent(mainFrame,
						ControllerComponentType.AXIS, SDLGamepad.SDL_GAMEPAD_AXIS_RIGHT_TRIGGER)), constraints);

		constraints.insets = new Insets(4, 0, 44, 0);

		constraints.gridx = 0;
		constraints.gridy = 1;
		assignmentsPanel
				.add(createComponentButton(Main.strings.getString("LEFT_SHOULDER"), new ControllerComponent(mainFrame,
						ControllerComponentType.BUTTON, SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER)), constraints);

		constraints.gridx = 4;
		constraints.gridy = 1;
		assignmentsPanel
				.add(createComponentButton(Main.strings.getString("RIGHT_SHOULDER"), new ControllerComponent(mainFrame,
						ControllerComponentType.BUTTON, SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER)), constraints);

		constraints.insets = new Insets(0, 0, 0, 0);

		constraints.gridx = 0;
		constraints.gridy = 2;
		assignmentsPanel.add(new Stick(mainFrame, Stick.StickType.LEFT), constraints);

		constraints.gridx = 1;
		constraints.gridy = 2;
		assignmentsPanel.add(createComponentButton(Main.strings.getString("BACK_BUTTON"),
				new ControllerComponent(mainFrame, ControllerComponentType.BUTTON, SDLGamepad.SDL_GAMEPAD_BUTTON_BACK)),
				constraints);

		constraints.gridx = 2;
		constraints.gridy = 2;
		assignmentsPanel
				.add(createComponentButton(Main.strings.getString("GUIDE_BUTTON"), new ControllerComponent(mainFrame,
						ControllerComponentType.BUTTON, SDLGamepad.SDL_GAMEPAD_BUTTON_GUIDE)), constraints);

		constraints.gridx = 3;
		constraints.gridy = 2;
		assignmentsPanel
				.add(createComponentButton(Main.strings.getString("START_BUTTON"), new ControllerComponent(mainFrame,
						ControllerComponentType.BUTTON, SDLGamepad.SDL_GAMEPAD_BUTTON_START)), constraints);

		constraints.gridx = 4;
		constraints.gridy = 2;
		assignmentsPanel.add(new FourWay(this, "Y_BUTTON",
				new ControllerComponent(mainFrame, ControllerComponentType.BUTTON, SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH),
				"X_BUTTON",
				new ControllerComponent(mainFrame, ControllerComponentType.BUTTON, SDLGamepad.SDL_GAMEPAD_BUTTON_WEST),
				"B_BUTTON",
				new ControllerComponent(mainFrame, ControllerComponentType.BUTTON, SDLGamepad.SDL_GAMEPAD_BUTTON_EAST),
				"A_BUTTON", new ControllerComponent(mainFrame, ControllerComponentType.BUTTON,
						SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH)),
				constraints);

		constraints.gridx = 1;
		constraints.gridy = 3;
		assignmentsPanel
				.add(new FourWay(this, "DPAD_UP",
						new ControllerComponent(
								mainFrame, ControllerComponentType.BUTTON, SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_UP),
						"DPAD_LEFT",
						new ControllerComponent(
								mainFrame, ControllerComponentType.BUTTON, SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_LEFT),
						"DPAD_RIGHT",
						new ControllerComponent(mainFrame, ControllerComponentType.BUTTON,
								SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_RIGHT),
						"DPAD_DOWN", new ControllerComponent(mainFrame, ControllerComponentType.BUTTON,
								SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_DOWN)),
						constraints);

		constraints.gridx = 3;
		constraints.gridy = 3;
		assignmentsPanel.add(new Stick(mainFrame, Stick.StickType.RIGHT), constraints);

		final var centeringPanel = new JPanel(new GridBagLayout()) {

			private static final Stroke CONTROLLER_STROKE = new BasicStroke(5f, BasicStroke.CAP_ROUND,
					BasicStroke.JOIN_ROUND);

			private static final double EDGE_FALLOFF = 54d;

			private static final double MARGIN = 20d;

			private static final double SHADOW_BLUR_RADIUS = 6d;

			private static final double SHADOW_OFFSET = 8d;

			private static final int TEXTURE_TILE_SIZE = 8;

			private static final Path2D controllerPath;

			private static final TexturePaint controllerTexture;

			@Serial
			private static final long serialVersionUID = -3144368069964550322L;

			static {
				controllerPath = new Path2D.Float();
				controllerPath.moveTo(0.0, -0.0615);
				controllerPath.curveTo(0.0938, -0.0615, 0.1411, -0.0665, 0.1962, -0.0815);
				controllerPath.curveTo(0.2712, -0.1045, 0.4025, -0.1045, 0.4686, -0.0565);
				controllerPath.curveTo(0.5524, 0.0055, 0.6406, 0.4435, 0.6406, 0.6826);
				controllerPath.curveTo(0.6406, 0.9026, 0.5821, 0.9926, 0.5061, 0.9726);
				controllerPath.curveTo(0.43, 0.9526, 0.3716, 0.8026, 0.2867, 0.7235);
				controllerPath.curveTo(0.2283, 0.6744, 0.1433, 0.6744, 0.0, 0.6744);
				controllerPath.curveTo(-0.1433, 0.6744, -0.2283, 0.6744, -0.2867, 0.7235);
				controllerPath.curveTo(-0.3716, 0.8026, -0.43, 0.9526, -0.5061, 0.9726);
				controllerPath.curveTo(-0.5821, 0.9926, -0.6406, 0.9026, -0.6406, 0.6826);
				controllerPath.curveTo(-0.6406, 0.4435, -0.5524, 0.0055, -0.4686, -0.0565);
				controllerPath.curveTo(-0.4025, -0.1045, -0.2712, -0.1045, -0.1962, -0.0815);
				controllerPath.curveTo(-0.1411, -0.0665, -0.0938, -0.0615, 0.0, -0.0615);
				controllerPath.closePath();

				final var textureImage = new BufferedImage(TEXTURE_TILE_SIZE, TEXTURE_TILE_SIZE,
						BufferedImage.TYPE_INT_ARGB);
				final var g2d = textureImage.createGraphics();

				final var patternColor = new Color(48, 48, 48, 24);
				g2d.setColor(patternColor);
				g2d.drawLine(TEXTURE_TILE_SIZE / 4, TEXTURE_TILE_SIZE / 4,
						TEXTURE_TILE_SIZE / 2 + TEXTURE_TILE_SIZE / 4, TEXTURE_TILE_SIZE / 2 + TEXTURE_TILE_SIZE / 4);
				g2d.drawLine(TEXTURE_TILE_SIZE / 4, TEXTURE_TILE_SIZE / 2 + TEXTURE_TILE_SIZE / 4,
						TEXTURE_TILE_SIZE / 2 + TEXTURE_TILE_SIZE / 4, TEXTURE_TILE_SIZE / 4);

				g2d.dispose();

				controllerTexture = new TexturePaint(textureImage,
						new Rectangle2D.Float(0f, 0f, TEXTURE_TILE_SIZE, TEXTURE_TILE_SIZE));
			}

			private boolean cachedDark;

			private int cachedHeight = -1;

			private @Nullable BufferedImage cachedImage;

			private double cachedScaleX;

			private double cachedScaleY;

			private int cachedWidth = -1;

			private double originX;

			private double originY;

			private static Color blend(final Color from, final Color to, final float amount, final int alpha) {
				return new Color(Math.round(from.getRed() + (to.getRed() - from.getRed()) * amount),
						Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * amount),
						Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * amount), alpha);
			}

			private static float[] blur(final float[] source, final int width, final int height, final int radius) {
				final var result = source.clone();
				final var temp = new float[source.length];
				for (var pass = 0; pass < 3; pass++) {
					for (var y = 0; y < height; y++) {
						blurLine(result, temp, y * width, 1, width, radius);
					}
					for (var x = 0; x < width; x++) {
						blurLine(temp, result, x, width, height, radius);
					}
				}
				return result;
			}

			private static void blurLine(final float[] source, final float[] target, final int offset, final int stride,
					final int length, final int radius) {
				var sum = 0f;
				for (var i = 0; i < Math.min(radius, length); i++) {
					sum += source[offset + i * stride];
				}
				for (var i = 0; i < length; i++) {
					if (i + radius < length) {
						sum += source[offset + (i + radius) * stride];
					}
					if (i - radius - 1 >= 0) {
						sum -= source[offset + (i - radius - 1) * stride];
					}
					target[offset + i * stride] = sum / (2 * radius + 1);
				}
			}

			private static void fillGlow(final Graphics2D g2d, final Shape shape, final double x, final double y,
					final double radius, final Color color, final int alpha) {
				final var bounds = shape.getBounds2D();
				final var center = new Point2D.Double(bounds.getX() + bounds.getWidth() * x,
						bounds.getY() + bounds.getHeight() * y);
				final var transparent = new Color(color.getRed(), color.getGreen(), color.getBlue(), 0);

				g2d.setPaint(new RadialGradientPaint(center, (float) (bounds.getWidth() * radius),
						new float[] { 0f, 1f }, new Color[] {
								new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha), transparent }));
				g2d.fill(shape);
			}

			private static void paintController(final Graphics2D g2d, final Shape shape, final int width,
					final int height, final double scale, final boolean dark) {
				final var bounds = shape.getBounds2D();
				final var base = MainFrame.LIGHT_BLUE_COLOR;

				g2d.setPaint(new LinearGradientPaint((float) bounds.getCenterX(), (float) bounds.getMinY(),
						(float) bounds.getCenterX(), (float) bounds.getMaxY(), new float[] { 0f, 0.5f, 1f },
						new Color[] { blend(base, Color.WHITE, 0.25f, 150), blend(base, Color.BLACK, 0f, 140),
								blend(base, Color.BLACK, 0.35f, 160) }));
				g2d.fill(shape);

				g2d.setPaint(controllerTexture);
				g2d.fill(shape);

				fillGlow(g2d, shape, 0.5, 0.25, 0.45, Color.WHITE, dark ? 40 : 75);
				for (final var x : new double[] { 0.17, 0.83 }) {
					fillGlow(g2d, shape, x, 0.75, 0.2, Color.WHITE, dark ? 35 : 60);
				}
				fillGlow(g2d, shape, 0.5, 0.9, 0.28, Color.BLACK, 55);

				final var shading = (Graphics2D) g2d.create();
				try {
					shading.setTransform(new AffineTransform());
					final var transform = g2d.getTransform();
					final var maskImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
					final var g2d1 = maskImage.createGraphics();
					try {
						g2d1.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
						g2d1.setTransform(transform);
						g2d1.setColor(Color.WHITE);
						g2d1.fill(shape);
					} finally {
						g2d1.dispose();
					}

					final var pixels = maskImage.getRGB(0, 0, width, height, null, 0, width);
					final var mask = new float[pixels.length];
					for (var i = 0; i < pixels.length; i++) {
						mask[i] = (pixels[i] >>> 24) / 255f;
					}

					final var falloff = blur(mask, width, height, (int) Math.round(EDGE_FALLOFF * scale / 3.0));
					final var shadow = blur(mask, width, height, (int) Math.round(SHADOW_BLUR_RADIUS * scale));
					final var shadowOffset = (int) Math.round(SHADOW_OFFSET * scale);

					for (var y = 0; y < height; y++) {
						for (var x = 0; x < width; x++) {
							final var i = y * width + x;

							final var edge = 1f - Math.clamp((falloff[i] - 0.5f) * 2f, 0f, 1f);
							final var edgeAlpha = edge * edge * 0.45f * mask[i];

							final var shadowAlpha = y >= shadowOffset
									? shadow[i - shadowOffset * width] * (1f - mask[i]) * (dark ? 0.6f : 0.35f)
									: 0f;

							pixels[i] = Math.round(Math.clamp(edgeAlpha + shadowAlpha, 0f, 1f) * 255f) << 24;
						}
					}

					final var result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
					result.setRGB(0, 0, width, height, pixels, 0, width);
					shading.drawImage(result, 0, 0, null);
				} finally {
					shading.dispose();
				}

				g2d.setStroke(CONTROLLER_STROKE);
				g2d.setColor(dark ? Color.LIGHT_GRAY : Color.BLACK);
				g2d.draw(shape);
			}

			@Override
			protected void paintComponent(final Graphics g) {
				super.paintComponent(g);

				final var bounds = assignmentsPanel.getBounds();
				if (bounds.isEmpty()) {
					return;
				}

				final var g2d = (Graphics2D) g.create();
				try {
					final var transform = g2d.getTransform();
					final var scaleX = transform.getScaleX();
					final var scaleY = transform.getScaleY();
					final var dark = mainFrame.isDarkLookAndFeel();

					if (cachedImage == null || bounds.width != cachedWidth || bounds.height != cachedHeight
							|| scaleX != cachedScaleX || scaleY != cachedScaleY || dark != cachedDark) {
						final var shape = AffineTransform.getScaleInstance(bounds.width, bounds.height)
								.createTransformedShape(controllerPath);
						final var outline = CONTROLLER_STROKE.createStrokedShape(shape).getBounds2D();

						final var imageWidth = (int) Math.ceil((outline.getWidth() + 2.0 * MARGIN) * scaleX);
						final var imageHeight = (int) Math.ceil((outline.getHeight() + 2.0 * MARGIN) * scaleY);

						final var graphicsConfiguration = g2d.getDeviceConfiguration();
						final var image = graphicsConfiguration != null
								? graphicsConfiguration.createCompatibleImage(imageWidth, imageHeight,
										Transparency.TRANSLUCENT)
								: new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB_PRE);

						final var imageGraphics = image.createGraphics();
						try {
							imageGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
									RenderingHints.VALUE_ANTIALIAS_ON);
							imageGraphics.scale(scaleX, scaleY);
							imageGraphics.translate(MARGIN - outline.getX(), MARGIN - outline.getY());

							paintController(imageGraphics, shape, imageWidth, imageHeight, scaleX, dark);
						} finally {
							imageGraphics.dispose();
						}

						if (cachedImage != null) {
							cachedImage.flush();
						}
						cachedImage = image;
						cachedWidth = bounds.width;
						cachedHeight = bounds.height;
						cachedScaleX = scaleX;
						cachedScaleY = scaleY;
						cachedDark = dark;
						originX = outline.getX() - MARGIN;
						originY = outline.getY() - MARGIN;
					}

					g2d.translate(bounds.getCenterX() + originX, bounds.getCenterY() - 72 + originY);
					g2d.scale(1.0 / scaleX, 1.0 / scaleY);
					g2d.drawImage(cachedImage, 0, 0, null);
				} finally {
					g2d.dispose();
				}
			}
		};
		final var topSpacerConstraints = new GridBagConstraints();
		topSpacerConstraints.gridx = 0;
		topSpacerConstraints.gridy = 0;
		topSpacerConstraints.weighty = 0.1d;
		centeringPanel.add(Box.createGlue(), topSpacerConstraints);

		final var assignmentsConstraints = new GridBagConstraints();
		assignmentsConstraints.gridx = 0;
		assignmentsConstraints.gridy = 1;
		assignmentsConstraints.weighty = 0d;
		centeringPanel.add(assignmentsPanel, assignmentsConstraints);

		final var bottomSpacerConstraints = new GridBagConstraints();
		bottomSpacerConstraints.gridx = 0;
		bottomSpacerConstraints.gridy = 2;
		bottomSpacerConstraints.weighty = 1d;
		centeringPanel.add(Box.createGlue(), bottomSpacerConstraints);
		setViewportView(centeringPanel);
	}

	/// Throws an exception if the given dimension is not square (width != height).
	///
	/// @param dimension the dimension to check
	/// @throws IllegalArgumentException if `dimension` is not square
	private static void checkDimensionIsSquare(final Dimension dimension) {
		if (dimension.width != dimension.height) {
			throw new IllegalArgumentException("Parameter dimension is not square");
		}
	}

	/// Creates a [JButton] for a controller component, using a round
	/// [AssignmentsButton] for face and guide buttons and a standard [JButton] for
	/// all others.
	///
	/// @param name the localized display name of the component
	/// @param controllerComponent the controller component this button represents
	/// @return the configured button
	private JButton createComponentButton(final String name, final ControllerComponent controllerComponent) {
		final AssignmentsButton button;
		if (controllerComponent.type() == ControllerComponentType.BUTTON
				&& (controllerComponent.index() == SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH
						|| controllerComponent.index() == SDLGamepad.SDL_GAMEPAD_BUTTON_EAST
						|| controllerComponent.index() == SDLGamepad.SDL_GAMEPAD_BUTTON_WEST
						|| controllerComponent.index() == SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH
						|| controllerComponent.index() == SDLGamepad.SDL_GAMEPAD_BUTTON_BACK
						|| controllerComponent.index() == SDLGamepad.SDL_GAMEPAD_BUTTON_START
						|| controllerComponent.index() == SDLGamepad.SDL_GAMEPAD_BUTTON_GUIDE)) {
			button = new AssignmentsButton(mainFrame, new EditComponentAction(mainFrame, name, controllerComponent),
					false) {

				@Serial
				private static final long serialVersionUID = 8467379031897370934L;

				@Override
				public boolean contains(final int x, final int y) {
					final var radius = getDiameter() / 2;
					return Point2D.distance(x, y, getWidth() / 2d, getHeight() / 2d) < radius;
				}

				private int getDiameter() {
					return Math.min(getWidth(), getHeight());
				}

				@Override
				public boolean isContentAreaFilled() {
					return false;
				}

				@Override
				protected void paintBorder(final Graphics g) {
					if (!isBorderPainted()) {
						return;
					}

					final var g2d = (Graphics2D) g;
					beginBorder(g2d);

					final var diameter = getDiameter() - 2;
					final var radius = diameter / 2;
					g2d.drawOval(getWidth() / 2 - radius, getHeight() / 2 - radius, diameter, diameter);
				}

				@Override
				protected void paintComponent(final Graphics g) {
					final var diameter = getDiameter() - 3;
					final var radius = diameter / 2;

					final var width = getWidth();
					final var height = getHeight();

					final var g2d = (Graphics2D) g;

					if (contentAreaFilled) {
						beginBackground(g2d);

						final var ovalWidth = width % 2 != 0 ? width + 1 : width;
						final var ovalHeight = height % 2 != 0 ? height + 1 : height;

						g2d.fillOval(ovalWidth / 2 - radius, ovalHeight / 2 - radius, diameter, diameter);
					}

					final var text = getText();
					if (text != null && !text.isEmpty()) {
						beginForeground(g2d);
						final var metrics = g2d.getFontMetrics(getFont());
						final var stringWidth = metrics.stringWidth(text);
						final var ascent = metrics.getAscent();
						final var textHeight = metrics.getHeight();

						final var tx = width / 2 - stringWidth / 2;
						final var ty = height / 2 + ascent - textHeight / 2;

						final var textRect = new Rectangle(tx, ty - ascent, stringWidth, textHeight);
						paintText(g, textRect, text);
					}
				}

				@Override
				public void setMaximumSize(final Dimension maximumSize) {
					checkDimensionIsSquare(maximumSize);
					super.setMaximumSize(maximumSize);
				}

				@Override
				public void setMinimumSize(final Dimension minimumSize) {
					checkDimensionIsSquare(minimumSize);
					super.setMinimumSize(minimumSize);
				}

				@Override
				public void setPreferredSize(final Dimension preferredSize) {
					checkDimensionIsSquare(preferredSize);
					super.setPreferredSize(preferredSize);
				}
			};
		} else {
			button = new AssignmentsButton(mainFrame, new EditComponentAction(mainFrame, name, controllerComponent),
					true);
		}

		final Dimension dimension;
		if (controllerComponent.type() == ControllerComponentType.BUTTON
				&& (!button.square || controllerComponent.index() == SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_DOWN
						|| controllerComponent.index() == SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_LEFT
						|| controllerComponent.index() == SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_RIGHT
						|| controllerComponent.index() == SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_UP)) {
			final var size = controllerComponent.index() == SDLGamepad.SDL_GAMEPAD_BUTTON_GUIDE
					? BUTTON_HEIGHT + BUTTON_HEIGHT / 2
					: BUTTON_HEIGHT;
			dimension = new Dimension(size, size);
		} else {
			dimension = new Dimension(135, BUTTON_HEIGHT);
		}
		button.setPreferredSize(dimension);

		return button;
	}

	/// Prevents deserialization.
	///
	/// @param ignoredStream unused
	/// @throws NotSerializableException always
	@Serial
	private void readObject(final ObjectInputStream ignoredStream) throws NotSerializableException {
		throw new NotSerializableException(AssignmentsScrollPane.class.getName());
	}

	/// Prevents serialization.
	///
	/// @param ignoredStream unused
	/// @throws NotSerializableException always
	@Serial
	private void writeObject(final ObjectOutputStream ignoredStream) throws NotSerializableException {
		throw new NotSerializableException(AssignmentsScrollPane.class.getName());
	}

	/// The base class for all buttons in [AssignmentsScrollPane].
	///
	/// Handles theme-aware rendering using FlatLaf UI colors and supports round or
	/// shaped button painting with anti-aliased graphics.
	private static class AssignmentsButton extends JButton {

		/// Stroke used for drawing the border of the button.
		private static final Stroke BORDER_STROKE = new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

		@Serial
		private static final long serialVersionUID = 5458020346838696827L;

		/// The main application instance.
		@SuppressWarnings({ "serial", "RedundantSuppression" })
		private final MainFrame mainFrame;

		/// Whether the button has square corners.
		private final boolean square;

		/// Whether the content area of this button should be painted.
		boolean contentAreaFilled = true;

		/// The color used for disabled button text.
		@Nullable
		Color disabledText;

		/// The theme color used for the button border in its normal state.
		private @Nullable Color borderColor;

		/// The theme background color used when the button is disabled.
		private @Nullable Color disabledBackground;

		/// The theme border color used when the button is disabled.
		private @Nullable Color disabledBorderColor;

		/// The theme background color used when the button is focused.
		private @Nullable Color focusedBackground;

		/// The theme border color used when the button is focused.
		private @Nullable Color focusedBorderColor;

		/// The theme background color used when the button is hovered.
		private @Nullable Color hoverBackground;

		/// The theme border color used when the button is hovered.
		private @Nullable Color hoverBorderColor;

		/// The theme background color used when the button is pressed.
		private @Nullable Color pressedBackground;

		/// Constructs an [AssignmentsButton] with no associated action.
		///
		/// @param mainFrame the main frame instance
		private AssignmentsButton(final MainFrame mainFrame) {
			this.mainFrame = mainFrame;
			square = false;
			super();
		}

		/// Constructs an [AssignmentsButton] with the given action.
		///
		/// @param mainFrame the main frame instance
		/// @param action the action to associate with this button
		/// @param square `true` to make the button square, `false` for round corners
		private AssignmentsButton(final MainFrame mainFrame, final Action action, final boolean square) {
			this.mainFrame = mainFrame;
			this.square = square;
			super(action);

			if (square) {
				putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_SQUARE);
			}
		}

		/// Configures the graphics context for painting the button's background by
		/// enabling antialiasing and setting the state-dependent background color.
		///
		/// @param g2d the graphics context to configure
		final void beginBackground(final Graphics2D g2d) {
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			final var baseColor = getBackground();
			final var background = FlatButtonUI.buttonStateColor(this, baseColor, disabledBackground, focusedBackground,
					hoverBackground, pressedBackground);
			g2d.setColor(background != null ? FlatUIUtils.deriveColor(background, baseColor) : baseColor);
		}

		/// Configures the graphics context for painting the button's border by enabling
		/// antialiasing if needed and setting the state-dependent border color.
		///
		/// @param g2d the graphics context to configure
		final void beginBorder(final Graphics2D g2d) {
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
					!square ? RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF);
			g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

			g2d.setStroke(BORDER_STROKE);

			final var color = FlatButtonUI.buttonStateColor(this, borderColor, disabledBorderColor, focusedBorderColor,
					hoverBorderColor, null);
			g2d.setColor(color);
		}

		/// Configures the graphics context for painting the button's foreground (text
		/// and icons) by setting the state-dependent foreground color.
		///
		/// @param g2d the graphics context to configure
		final void beginForeground(final Graphics2D g2d) {
			g2d.setColor(getForeground());
		}

		@Override
		protected void paintBorder(final Graphics g) {
			if (!isBorderPainted()) {
				return;
			}

			final var g2d = (Graphics2D) g.create();
			try {
				FlatUIUtils.setRenderingHints(g2d);
				beginBorder(g2d);

				if (!(g2d.getStroke() instanceof final BasicStroke basicStroke)) {
					throw new UnsupportedOperationException();
				}

				final var lineWidth = basicStroke.getLineWidth();
				final var halfLineWidth = lineWidth / 2f;

				final var focusWidth = FlatUIUtils.getBorderFocusWidth(this);
				final var arc = FlatUIUtils.getBorderArc(this);

				final var outlineArc = Math.max(0f, arc - lineWidth);
				final var inset = focusWidth + halfLineWidth;

				final var outline = FlatUIUtils.createComponentRectangle(inset, inset, getWidth() - 2f * inset,
						getHeight() - 2f * inset, outlineArc);

				g2d.draw(outline);
			} finally {
				g2d.dispose();
			}
		}

		/// Paints the given text within the specified rectangle, wrapping it onto two
		/// lines at the centermost space when the text contains spaces.
		///
		/// @param g the graphics context
		/// @param textRect the bounding rectangle in which to paint the text
		/// @param text the text to paint
		final void paintText(final Graphics g, final Rectangle textRect, final String text) {
			final var foreground = isEnabled() ? getForeground() : disabledText;

			if (text.length() > 1) {
				final var center = text.length() / 2;
				var centermostSpaceIndex = -1;
				var minDistance = Integer.MAX_VALUE;

				for (var i = 0; i < text.length(); i++) {
					if (text.charAt(i) == ' ') {
						final var distance = Math.abs(i - center);
						if (distance < minDistance) {
							minDistance = distance;
							centermostSpaceIndex = i;
						}
					}
				}

				if (centermostSpaceIndex != -1) {
					final var firstLine = text.substring(0, centermostSpaceIndex);
					final var secondLine = text.substring(centermostSpaceIndex + 1);

					final var metrics = getFontMetrics(g.getFont());
					final var firstLineWidth = metrics.stringWidth(firstLine);
					final var secondLineWidth = metrics.stringWidth(secondLine);
					final var textHeight = metrics.getHeight();

					final var firstLineRect = new Rectangle(textRect.x + (textRect.width - firstLineWidth) / 2,
							textRect.y + (textRect.height - 2 * textHeight) / 2, firstLineWidth, textHeight);
					final var secondLineRect = new Rectangle(textRect.x + (textRect.width - secondLineWidth) / 2,
							textRect.y + (textRect.height - 2 * textHeight) / 2 + textHeight, secondLineWidth,
							textHeight);

					FlatButtonUI.paintText(g, this, firstLineRect, firstLine, foreground);
					FlatButtonUI.paintText(g, this, secondLineRect, secondLine, foreground);
					return;
				}
			}

			FlatButtonUI.paintText(g, this, textRect, text, foreground);
		}

		/// Prevents deserialization.
		///
		/// @param ignoredStream unused
		/// @throws NotSerializableException always
		@Serial
		private void readObject(final ObjectInputStream ignoredStream) throws NotSerializableException {
			throw new NotSerializableException(AssignmentsButton.class.getName());
		}

		@Override
		public final void setContentAreaFilled(final boolean b) {
			contentAreaFilled = b;
		}

		@Override
		public final void updateUI() {
			super.updateUI();

			focusedBackground = UIManager.getColor("Button.focusedBackground");
			hoverBackground = UIManager.getColor("Button.hoverBackground");
			pressedBackground = UIManager.getColor("Button.pressedBackground");
			disabledBackground = UIManager.getColor("Button.disabledBackground");
			disabledBorderColor = UIManager.getColor("Button.disabledBorderColor");
			disabledText = UIManager.getColor("Button.disabledText");

			focusedBorderColor = MainFrame.LIGHT_BLUE_COLOR.brighter();

			if (mainFrame.isDarkLookAndFeel()) {
				borderColor = Color.LIGHT_GRAY;
				hoverBorderColor = Color.WHITE;
			} else {
				borderColor = Color.BLACK;
				hoverBorderColor = Color.GRAY;
			}

			final var background = FlatButtonUI.buttonStateColor(this, getBackground(), null, focusedBackground,
					hoverBackground, pressedBackground);
			setBackground(background);
		}

		/// Prevents serialization.
		///
		/// @param ignoredStream unused
		/// @throws NotSerializableException always
		@Serial
		private void writeObject(final ObjectOutputStream ignoredStream) throws NotSerializableException {
			throw new NotSerializableException(AssignmentsButton.class.getName());
		}
	}

	/// A custom button used to represent compound stick controls, supporting
	/// pie-shaped segments for directional axes and a circular center region for
	/// the stick press button.
	///
	/// Multiple instances share a button model when they represent two ends of the
	/// same axis, so that hover and press state is synchronized. The button's hit
	/// area and painted shape are determined by its [CompoundButtonLocation].
	private static final class CompoundButton extends AssignmentsButton {

		@Serial
		private static final long serialVersionUID = 5560396295119690740L;

		/// The position of this button within the circular stick control.
		private final CompoundButtonLocation buttonLocation;

		/// The preferred size inherited from the parent panel.
		private final Dimension preferredSize;

		/// The cached bounding rectangle used to detect when the shape must be
		/// recomputed.
		@SuppressWarnings({ "serial", "RedundantSuppression" })
		private @Nullable Shape base;

		/// The cached hit and paint shape for this button.
		@SuppressWarnings({ "serial", "RedundantSuppression" })
		private @Nullable Shape shape;

		/// Whether this button can display a swap indicator when sticks are swapped.
		private boolean swapTextPossible;

		/// The display text rendered via the icon painter.
		private @Nullable String text;

		/// Constructs a center [CompoundButton] for the stick-press component.
		///
		/// @param mainFrame the main frame instance
		/// @param parentPanel the parent panel whose preferred size governs this
		/// button's preferred size
		/// @param controllerComponent the controller component this button represents
		private CompoundButton(final MainFrame mainFrame, final JPanel parentPanel,
				final ControllerComponent controllerComponent) {
			this(mainFrame, parentPanel, controllerComponent, CompoundButtonLocation.CENTER, null);
		}

		/// Constructs a [CompoundButton] at the specified location, optionally sharing
		/// its button model with a peer button representing the opposite end of the
		/// same axis.
		///
		/// @param mainFrame the main frame instance
		/// @param parentPanel the parent panel whose preferred size governs this
		/// button's preferred size
		/// @param controllerComponent the controller component this button represents
		/// @param buttonLocation the position of this button within the circular stick
		/// control
		/// @param peer the opposing axis button that shares this button's model or
		/// `null` if there is no peer
		private CompoundButton(final MainFrame mainFrame, final JPanel parentPanel,
				final ControllerComponent controllerComponent, final CompoundButtonLocation buttonLocation,
				final @Nullable CompoundButton peer) {
			super(mainFrame);

			preferredSize = parentPanel.getPreferredSize();
			this.buttonLocation = buttonLocation;
			if (peer != null) {
				setModel(peer.getModel());
				model.removeActionListener(actionListener);
			}

			model.addChangeListener(_ -> {
				if (model.isRollover()) {
					getParent().setComponentZOrder(this, 0);
				}
			});

			final var componentType = controllerComponent.type();
			final var componentIndex = controllerComponent.index();
			final var swapLeftAndRightSticks = mainFrame.isSwapLeftAndRightSticks();

			if (componentType == ControllerComponentType.BUTTON) {
				switch (componentIndex) {
				case SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_STICK -> {
					setAction(new EditComponentAction(mainFrame,
							Main.strings.getString(swapLeftAndRightSticks ? "RIGHT_STICK" : "LEFT_STICK"),
							controllerComponent));

					text = Main.strings.getString(swapLeftAndRightSticks ? "RIGHT_STICK" : "LEFT_STICK");

					swapTextPossible = true;
				}
				case SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK -> {
					setAction(new EditComponentAction(mainFrame,
							Main.strings.getString(swapLeftAndRightSticks ? "LEFT_STICK" : "RIGHT_STICK"),
							controllerComponent));
					text = Main.strings.getString(swapLeftAndRightSticks ? "LEFT_STICK" : "RIGHT_STICK");

					swapTextPossible = true;
				}
				default -> throw buildInvalidComponentIndexException(componentType, componentIndex);
				}
			} else {
				switch (componentIndex) {
				case SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX -> setAction(new EditComponentAction(mainFrame,
						Main.strings.getString(swapLeftAndRightSticks ? "RIGHT_STICK_X_AXIS" : "LEFT_STICK_X_AXIS"),
						controllerComponent));
				case SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY -> setAction(new EditComponentAction(mainFrame,
						Main.strings.getString(swapLeftAndRightSticks ? "RIGHT_STICK_Y_AXIS" : "LEFT_STICK_Y_AXIS"),
						controllerComponent));
				case SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX -> setAction(new EditComponentAction(mainFrame,
						Main.strings.getString(swapLeftAndRightSticks ? "LEFT_STICK_X_AXIS" : "RIGHT_STICK_X_AXIS"),
						controllerComponent));
				case SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY -> setAction(new EditComponentAction(mainFrame,
						Main.strings.getString(swapLeftAndRightSticks ? "LEFT_STICK_Y_AXIS" : "RIGHT_STICK_Y_AXIS"),
						controllerComponent));
				default -> throw buildInvalidComponentIndexException(componentType, componentIndex);
				}
			}

			setIcon(new Icon() {

				@Override
				public int getIconHeight() {
					return preferredSize.height;
				}

				@Override
				public int getIconWidth() {
					return preferredSize.width;
				}

				private Rectangle getTextRectangle(final String text, final Graphics2D g2d, final int x, final int y,
						final int line) {
					final var metrics = g2d.getFontMetrics(getFont());
					final var textHeight = metrics.getHeight();
					final var ascent = metrics.getAscent();

					final var stringWidth = metrics.stringWidth(text);
					final var tx = x + (getIconWidth() - stringWidth) / 2;
					final var ty = y + (getIconHeight() - textHeight) / 2 + ascent;

					return new Rectangle(tx, ty - ascent + line * textHeight, stringWidth, textHeight);
				}

				@Override
				public void paintIcon(final Component c, final Graphics g, final int x, final int y) {
					final var g2d = (Graphics2D) g;

					if (contentAreaFilled) {
						beginBackground(g2d);
						initShape();
						g2d.fill(shape);
					}

					if (text == null) {
						return;
					}

					beginForeground(g2d);
					switch (buttonLocation) {
					case CENTER -> {
						final var textRect = getTextRectangle(text, g2d, x, y, 0);
						paintText(g, textRect, text);

						if (swapTextPossible && mainFrame.isSwapLeftAndRightSticks()) {
							final var swappedTextRect = getTextRectangle(MainFrame.SWAPPED_SYMBOL, g2d, x, y, 1);
							paintText(g, swappedTextRect, MainFrame.SWAPPED_SYMBOL);
						}
					}
					case EAST -> {
						final var text = "→";
						final var textRect = getTextRectangle(text, g2d, x + (int) (getWidth() * 0.375), y, 0);
						paintText(g, textRect, text);
					}
					case NORTH -> {
						final var text = "↑";
						final var textRect = getTextRectangle(text, g2d, x, y - (int) (getHeight() * 0.375), 0);
						paintText(g, textRect, text);
					}
					case WEST -> {
						final var text = "←";
						final var textRect = getTextRectangle(text, g2d, x - (int) (getWidth() * 0.375), y, 0);
						paintText(g, textRect, text);
					}
					case SOUTH -> {
						final var text = "↓";
						final var textRect = getTextRectangle(text, g2d, x, y + (int) (getHeight() * 0.375), 0);
						paintText(g, textRect, text);
					}
					}
				}
			});

			initShape();
		}

		/// Builds an [IllegalArgumentException] describing an unrecognized component
		/// index for the given component type.
		///
		/// @param controllerComponentType the type of component that was being
		/// processed
		/// @param componentIndex the unrecognized index value
		/// @return an exception with a descriptive message
		private static IllegalArgumentException buildInvalidComponentIndexException(
				final ControllerComponentType controllerComponentType, final int componentIndex) {
			return new IllegalArgumentException(
					"Invalid componentIndex for " + ControllerComponentType.class.getSimpleName() + " "
							+ controllerComponentType + ": " + componentIndex);
		}

		@Override
		public boolean contains(final int x, final int y) {
			initShape();
			Objects.requireNonNull(shape, "Field shape must not be null");

			return shape.contains(x, y);
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(preferredSize);
		}

		@Override
		public @Nullable String getText() {
			return null;
		}

		/// Initializes or recomputes the button's hit and paint shape based on its
		/// current bounds and [CompoundButtonLocation].
		///
		/// For the center location the shape is a filled circle; for directional
		/// locations it is a 90-degree pie arc with the center circle subtracted. The
		/// shape is only recomputed when the bounds have changed.
		private void initShape() {
			if (shape != null && getBounds().equals(base)) {
				return;
			}

			base = getBounds();

			final var innerSize = getWidth() * 0.5f;
			final var innerPos = innerSize * 0.5f;
			final var innerShape = new Ellipse2D.Float(innerPos, innerPos, innerSize, innerSize);

			if (CompoundButtonLocation.CENTER == buttonLocation) {
				shape = innerShape;
			} else {
				final var outerShape = new Arc2D.Float(1, 1, getWidth() - 2, getHeight() - 2, buttonLocation.startAngle,
						90f, Arc2D.PIE);
				final var outerArea = new Area(outerShape);
				outerArea.subtract(new Area(innerShape));
				shape = outerArea;
			}
		}

		@Override
		public boolean isContentAreaFilled() {
			return false;
		}

		@Override
		protected void paintBorder(final Graphics g) {
			if (!isBorderPainted()) {
				return;
			}

			final var g2d = (Graphics2D) g;
			beginBorder(g2d);
			initShape();
			g2d.draw(shape);
		}

		@Override
		protected void paintComponent(final Graphics g) {
			initShape();
			super.paintComponent(g);
		}

		/// Prevents deserialization.
		///
		/// @param ignoredStream unused
		/// @throws NotSerializableException always
		@Serial
		private void readObject(final ObjectInputStream ignoredStream) throws NotSerializableException {
			throw new NotSerializableException(CompoundButton.class.getName());
		}

		@Override
		public void setText(final String text) {
			this.text = text;
		}

		/// Prevents serialization.
		///
		/// @param ignoredStream unused
		/// @throws NotSerializableException always
		@Serial
		private void writeObject(final ObjectOutputStream ignoredStream) throws NotSerializableException {
			throw new NotSerializableException(CompoundButton.class.getName());
		}

		/// Specifies the position of a compound button segment within a circular stick
		/// control.
		///
		/// Each location defines the arc start angle for rendering its pie-shaped
		/// region.
		private enum CompoundButtonLocation {

			/// East (right) segment.
			EAST(-45f),

			/// Center (stick press) region.
			CENTER(0f),

			/// North (up) segment.
			NORTH(45f),

			/// West (left) segment.
			WEST(135f),

			/// South (down) segment.
			SOUTH(225f);

			/// The arc start angle in degrees for this location's pie-shaped segment.
			final float startAngle;

			/// Constructs a [CompoundButtonLocation] constant with the given arc start
			/// angle.
			///
			/// @param startAngle the start angle in degrees for the pie-arc segment
			CompoundButtonLocation(final float startAngle) {
				this.startAngle = startAngle;
			}
		}
	}

	/// An action that opens the [EditActionsDialog] for editing the assignments of
	/// a specific controller component.
	///
	/// The action name and short description are derived from the component's
	/// localized label and are used as the button text and tooltip respectively.
	private static final class EditComponentAction extends AbstractAction {

		@Serial
		private static final long serialVersionUID = -2879419156880580931L;

		/// The controller component whose assignments this action edits.
		@SuppressWarnings({ "serial", "RedundantSuppression" })
		private final ControllerComponent controllerComponent;

		/// The main application instance.
		@SuppressWarnings({ "serial", "RedundantSuppression" })
		private final MainFrame mainFrame;

		/// The localized display name of the component.
		private final String name;

		/// Constructs an [EditComponentAction] that will open the assignment editor for
		/// the given component.
		///
		/// @param mainFrame the main frame instance
		/// @param name the localized display name of the component
		/// @param controllerComponent the controller component to edit
		private EditComponentAction(final MainFrame mainFrame, final String name,
				final ControllerComponent controllerComponent) {
			this.mainFrame = mainFrame;
			this.name = name;
			this.controllerComponent = controllerComponent;

			putValue(NAME, name);
			putValue(SHORT_DESCRIPTION,
					MessageFormat.format(Main.strings.getString("EDIT_COMPONENT_ACTION_DESCRIPTION"), name));
		}

		@Override
		public void actionPerformed(final ActionEvent e) {
			final var editComponentDialog = new EditActionsDialog(mainFrame, controllerComponent, name);
			editComponentDialog.addWindowListener(new WindowAdapter() {

				@Override
				public void windowClosed(final WindowEvent e) {
					mainFrame.setEditActionsDialogOpen(false);
				}

				@Override
				public void windowOpened(final WindowEvent e) {
					mainFrame.setEditActionsDialogOpen(true);
				}
			});
			editComponentDialog.setVisible(true);
		}

		/// Prevents deserialization.
		///
		/// @param ignoredStream unused
		/// @throws NotSerializableException always
		@Serial
		private void readObject(final ObjectInputStream ignoredStream) throws NotSerializableException {
			throw new NotSerializableException(EditComponentAction.class.getName());
		}

		/// Prevents serialization.
		///
		/// @param ignoredStream unused
		/// @throws NotSerializableException always
		@Serial
		private void writeObject(final ObjectOutputStream ignoredStream) throws NotSerializableException {
			throw new NotSerializableException(EditComponentAction.class.getName());
		}
	}

	/// A panel containing four buttons arranged in a cross-pattern, used for the
	/// D-pad and the face button cluster (A, B, X, Y).
	///
	/// Each arm of the cross is a separate component button created via
	/// [AssignmentsScrollPane#createComponentButton], laid out in a
	/// [java.awt.GridBagLayout] with the up button at row 0, left and right at row
	/// 1, and down at row 2.
	private static final class FourWay extends JPanel {

		@Serial
		private static final long serialVersionUID = -5178710302755638535L;

		/// Constructs a [FourWay] with buttons for the up, left, right, and down
		/// directions.
		///
		/// @param assignmentsScrollPane the parent assignments scroll pane
		/// @param upLabelKey the resource bundle key used to look up the localized
		/// label for the up button
		/// @param upControllerComponent the controller component for the up direction
		/// @param leftLabelKey the resource bundle key used to look up the localized
		/// label for the left button
		/// @param leftControllerComponent the controller component for the left
		/// direction
		/// @param rightLabelKey the resource bundle key used to look up the localized
		/// label for the right button
		/// @param rightControllerComponent the controller component for the right
		/// direction
		/// @param downLabelKey the resource bundle key used to look up the localized
		/// label for the down button
		/// @param downControllerComponent the controller component for the down
		/// direction
		private FourWay(final AssignmentsScrollPane assignmentsScrollPane, final String upLabelKey,
				final ControllerComponent upControllerComponent, final String leftLabelKey,
				final ControllerComponent leftControllerComponent, final String rightLabelKey,
				final ControllerComponent rightControllerComponent, final String downLabelKey,
				final ControllerComponent downControllerComponent) {
			super(new GridBagLayout());

			setOpaque(false);

			final var constraints = new GridBagConstraints();
			constraints.insets = new Insets(2, 2, 2, 2);
			constraints.weightx = 1d;
			constraints.weighty = 1d;

			constraints.gridx = 1;
			constraints.gridy = 0;
			add(assignmentsScrollPane.createComponentButton(Main.strings.getString(upLabelKey), upControllerComponent),
					constraints);
			constraints.gridx = 0;
			constraints.gridy = 1;
			add(assignmentsScrollPane.createComponentButton(Main.strings.getString(leftLabelKey),
					leftControllerComponent), constraints);
			constraints.gridx = 2;
			constraints.gridy = 1;
			add(assignmentsScrollPane.createComponentButton(Main.strings.getString(rightLabelKey),
					rightControllerComponent), constraints);
			constraints.gridx = 1;
			constraints.gridy = 2;
			add(assignmentsScrollPane.createComponentButton(Main.strings.getString(downLabelKey),
					downControllerComponent), constraints);
		}
	}

	/// A panel representing a gamepad analog stick, composed of compound buttons
	/// for the stick press.
	///
	/// Contains one [CompoundButton] for the center (stick-press) region and four
	/// pie-shaped buttons for the north, south, east, and west axis directions.
	private static final class Stick extends JPanel {

		@Serial
		private static final long serialVersionUID = -8389190445101809929L;

		/// Constructs a [Stick] for the given stick type, adding compound buttons for
		/// the stick press and the four axis directions.
		///
		/// @param mainFrame the main frame instance
		/// @param type whether this panel represents the left or right stick
		private Stick(final MainFrame mainFrame, final StickType type) {
			final var preferredSize = new Dimension(171, 171);
			setPreferredSize(preferredSize);

			setLayout(new OverlayLayout(this));
			setOpaque(false);

			final var left = type == StickType.LEFT;

			add(new CompoundButton(mainFrame, this, new ControllerComponent(mainFrame, ControllerComponentType.BUTTON,
					left ? SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_STICK : SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK)));

			final var xControllerComponent = new ControllerComponent(mainFrame, ControllerComponentType.AXIS,
					left ? SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX : SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX);
			final var yControllerComponent = new ControllerComponent(mainFrame, ControllerComponentType.AXIS,
					left ? SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY : SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY);

			final var northernButton = new CompoundButton(mainFrame, this, yControllerComponent,
					CompoundButton.CompoundButtonLocation.NORTH, null);
			add(northernButton);
			final var westernButton = new CompoundButton(mainFrame, this, xControllerComponent,
					CompoundButton.CompoundButtonLocation.WEST, null);
			add(westernButton);
			add(new CompoundButton(mainFrame, this, xControllerComponent, CompoundButton.CompoundButtonLocation.EAST,
					westernButton));
			add(new CompoundButton(mainFrame, this, yControllerComponent, CompoundButton.CompoundButtonLocation.SOUTH,
					northernButton));
		}

		/// Identifies which analog stick (left or right) a [Stick] panel represents.
		///
		/// The value controls which SDL gamepad axis and button indices are used when
		/// constructing the [CompoundButton] children of the panel.
		private enum StickType {

			/// Left analog stick.
			LEFT,

			/// Right analog stick.
			RIGHT
		}
	}
}
