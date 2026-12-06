package oes.service;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Optional;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import oes.dao.DAOFactory;
import oes.dao.PhotoDAO;
import oes.exception.ValidationException;

/**
 * Business-tier logic for profile pictures. An upload is decoded and re-encoded as a small
 * PNG, so what gets stored and served is always a clean image, never the uploaded file itself.
 */
public class PhotoService {

    private static final int SIZE = 256;
    private static final int MAX_SOURCE_DIMENSION = 6000;

    private final PhotoDAO photoDAO;

    public PhotoService() {
        this.photoDAO = DAOFactory.getPhotoDAO();
    }

    public void saveUpload(int userId, byte[] upload) throws ValidationException {
        BufferedImage source = decode(upload);
        photoDAO.save(userId, toPng(squareCrop(source)));
    }

    public Optional<byte[]> find(int userId) {
        return photoDAO.find(userId);
    }

    private BufferedImage decode(byte[] upload) throws ValidationException {
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(upload))) {
            Iterator<ImageReader> readers = in == null ? null : ImageIO.getImageReaders(in);
            if (readers == null || !readers.hasNext()) {
                throw new ValidationException("That file is not a JPG or PNG image.");
            }
            ImageReader reader = readers.next();
            String format = reader.getFormatName().toLowerCase();
            if (!format.equals("png") && !format.equals("jpeg")) {
                reader.dispose();
                throw new ValidationException("That file is not a JPG or PNG image.");
            }
            try {
                reader.setInput(in);
                // Check the dimensions before decoding, so a small file can't expand into a huge image.
                if (reader.getWidth(0) > MAX_SOURCE_DIMENSION || reader.getHeight(0) > MAX_SOURCE_DIMENSION) {
                    throw new ValidationException("That image is too large. Use one under "
                            + MAX_SOURCE_DIMENSION + " pixels wide and high.");
                }
                return reader.read(0);
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new ValidationException("That image could not be read.");
        }
    }

    private BufferedImage squareCrop(BufferedImage src) {
        int side = Math.min(src.getWidth(), src.getHeight());
        int x = (src.getWidth() - side) / 2, y = (src.getHeight() - side) / 2;
        BufferedImage out = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, SIZE, SIZE, x, y, x + side, y + side, java.awt.Color.WHITE, null);
        g.dispose();
        return out;
    }

    private byte[] toPng(BufferedImage image) throws ValidationException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new ValidationException("That image could not be processed.");
        }
    }
}
