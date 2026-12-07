package org.eclipse.dex.server.demo.utils;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.NumberFormat;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.FileImageOutputStream;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;

import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ImageUtil {

	private static final Logger LOG = LoggerFactory.getLogger(ImageUtil.class);
	
	private static final String FILE_FOLDER = "c://temp//";
	
	public static byte[] getImage() {
		File file = new File("Java.png");
		if (file.exists()) {
			try {
				BufferedImage bufferedImage = ImageIO.read(file);
				ByteArrayOutputStream byteOutStream = new ByteArrayOutputStream();
				ImageIO.write(bufferedImage, "png", byteOutStream);
				return byteOutStream.toByteArray();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return null;
	}
	
	public static byte[] getImageOld(InputStream fileInputStream) {
		ByteArrayOutputStream bao = null;
		try {
			ByteArrayOutputStream byteOutStream = new ByteArrayOutputStream();			
			int bytesRead = 0;
            byte[] buff = new byte[1024];

            bao = new ByteArrayOutputStream();
            int i=0;
            while((bytesRead = fileInputStream.read(buff)) > 0) {
            	
                bao.write(buff, 0, bytesRead);
                LOG.info("i : " + i++);
            }
            byte[] fileByte = bao.toByteArray(); 
            LOG.info("fileByte length : " + fileByte.length);
            return fileByte;
		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
			// TODO: handle exception
		}
		
		return null;
	}
	
	public static byte[] getImageOld2(InputStream fileInputStream) {

		try {
			
			ByteArrayOutputStream buffer = new ByteArrayOutputStream();

			int bytesRead;
			byte[] data = new byte[16384];
			byte[] buff = new byte[1024];
			/*
			while((bytesRead = fileInputStream.read(buff)) > 0) {            	
				buffer.write(buff, 0, bytesRead);                
            }
			*/			
			while ((bytesRead = fileInputStream.read(data, 0, data.length)) != -1) {
				buffer.write(data, 0, bytesRead);
			}
			
			byte[] fileByte = buffer.toByteArray();
            LOG.info("fileByte length : " + fileByte.length);

            return fileByte;
		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
			// TODO: handle exception
		}
		
		return null;
	}
	
	public static byte[] getImage(InputStream inputStream) throws IOException {
	    final int bufLen = 4 * 0x400; // 4KB
	    byte[] buf = new byte[bufLen];
	    int readLen;
	    IOException exception = null;

	    try {
	        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
	            while ((readLen = inputStream.read(buf, 0, bufLen)) != -1) {	            	
	            	outputStream.write(buf, 0, readLen);
	            }

	            return outputStream.toByteArray();
	        }
	    } catch (IOException e) {
	        exception = e;
	        throw e;
	    } finally {
	    	/*
	        if (exception == null) inputStream.close();
	        else try {
	            inputStream.close();
	        } catch (IOException e) {
	            exception.addSuppressed(e);
	        }
	        */
	    }
	}
	
	public static void saveImage(InputStream stream) {
	      //File file = new File("output.png");
	      File file = new File("c:/Temp/output.jpg");
	      try(FileOutputStream outputStream = new FileOutputStream(file)) {
	         BufferedImage bufferedImage = ImageIO.read(stream);
	         ImageIO.write(bufferedImage, "jpeg", outputStream);
	         System.out.println("Image file location: "+file.getCanonicalPath());
	      } catch (IOException e) {
	         e.printStackTrace();
	      }
	   }

	
	  /**
	  * Encode image to string
	  * @param image The image to encode
	  * @param type jpeg, bmp, ...
	  * @return encoded string
	  */
	 public static String encodeToString(InputStream fileInputStream, String fileExtName) {
	     String imageString = null;
	     String changeString = null;
	     String content = null;
	     
	     try {
	    	 
	    	 byte[] fileArray = getImage(fileInputStream);	   
	    	 LOG.info("fileArray length : " + fileArray.length);
             imageString = new String(Base64.encodeBase64(fileArray));
             LOG.info("imageString : " + imageString);
             LOG.info("==================================================================");
             
             changeString = "data:image/"+ fileExtName +";base64, "+ imageString;
             //LOG.info("encodeToString : " + changeString);
             //content = content.replace(imageUrl[i], changeString);
             
	     } catch (Exception e) {
	         e.printStackTrace();
	     }
	     return changeString;
	 }
	 

	  /**
	  * Encode image to string
	  * @param image The image to encode
	  * @param type jpeg, bmp, ...
	  * @return encoded string
	  */
	 public static String encodeToString(byte[] fileArray, String fileExtName) {
	     String imageString = null;
	     String changeString = null;
	     String content = null;
	     try {
	    	 
	    	   
	    	LOG.info("fileArray length : " + fileArray.length);
            imageString = new String(Base64.encodeBase64(fileArray));
            LOG.debug("encodeToString imageString : " + imageString);
            LOG.info("==================================================================");
            
            changeString = "data:image/"+ fileExtName +";base64, "+ imageString;
            //LOG.info("encodeToString : " + changeString);
            //content = content.replace(imageUrl[i], changeString);
            
	     } catch (Exception e) {
	         e.printStackTrace();
	     }
	     return changeString;
	 }


//	/**
//     * Decode string to image
//     * @param imageString The string to decode
//     * @return decoded image
//     */
//    public static BufferedImage decodeToImage(String imageString) {
//
//        BufferedImage image = null;
//        byte[] imageByte;
//        try {
//            BASE64Decoder decoder = new BASE64Decoder();
//            imageByte = decoder.decodeBuffer(imageString);
//            ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
//            image = ImageIO.read(bis);
//            bis.close();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return image;
//    }
//
//    /**
//     * Encode image to string
//     * @param image The image to encode
//     * @param type jpeg, bmp, ...
//     * @return encoded string
//     */
//    public static String encodeToString(BufferedImage image, String type) {
//        String imageString = null;
//        ByteArrayOutputStream bos = new ByteArrayOutputStream();
//
//        try {
//            ImageIO.write(image, type, bos);
//            byte[] imageBytes = bos.toByteArray();
//
//            BASE64Encoder encoder = new BASE64Encoder();
//            imageString = encoder.encode(imageBytes);
//
//            bos.close();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//        return imageString;
//    }
//
//    public static void main (String args[]) throws IOException {
//        /* Test image to string and string to image start */
//        BufferedImage img = ImageIO.read(new File("files/img/TestImage.png"));
//        BufferedImage newImg;
//        String imgstr;
//        imgstr = encodeToString(img, "png");
//        System.out.println(imgstr);
//        newImg = decodeToImage(imgstr);
//        ImageIO.write(newImg, "png", new File("files/img/CopyOfTestImage.png"));
//        /* Test image to string and string to image finish */
//    }
	 
	 public static Response download(String fileName) {     
	    String fileLocation = FILE_FOLDER + fileName;
	    Response response = null;
	    NumberFormat myFormat = NumberFormat.getInstance();
	      myFormat.setGroupingUsed(true);
	     
	    // Retrieve the file 
	    File file = new File(FILE_FOLDER + fileName);
	    if (file.exists()) {
	      ResponseBuilder builder = Response.ok(file);
	      builder.header("Content-Disposition", "attachment; filename=" + file.getName());
	      response = builder.build();
	       
	      long file_size = file.length();
	            LOG.info(String.format("Inside downloadFile==> fileName: %s, fileSize: %s bytes", 
	                fileName, myFormat.format(file_size)));
	    } else {
	    	LOG.error(String.format("Inside downloadFile==> FILE NOT FOUND: fileName: %s", 
	                fileName));
	       
	      response = Response.status(404).
	              entity("FILE NOT FOUND: " + fileLocation).
	              type("text/plain").
	              build();
	    }
	      
	    return response;
	  }
	 
	 
	 //make thumbnail
	 public static boolean createThumbnail(String fileName, Integer maxWidthSize, Integer maxHeightSize) {
	    try {
	        int thumbnail_width = maxWidthSize;	                
	        int thumbnail_height = maxWidthSize;
	        
	        if(maxHeightSize != null) {
	        	thumbnail_height=maxHeightSize;
	        }	 
	        File origin_file_name = new File(fileName);
	            
	        String ext = getFileExt(fileName);
	        String newFileName = fileName.replace("." + ext, ".thumbnail." + ext);
	            
	        BufferedImage buffer_original_image = ImageIO.read(origin_file_name);
	            
	        double imgWidth = buffer_original_image.getWidth();
	        double imgHeight = buffer_original_image.getHeight();
	            
	        if(imgWidth < imgHeight) {
	            thumbnail_width = (int)((imgWidth / imgHeight) * maxWidthSize);
	        } else {
	        	thumbnail_height = (int)((imgHeight / imgWidth) * maxWidthSize);
	        	if(maxHeightSize != null) {
	        		thumbnail_height = (int)((imgHeight / imgWidth) * maxHeightSize);
	 	        }
	        }
	            
	        int imgType = (buffer_original_image.getTransparency() == Transparency.OPAQUE) ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB;
	        BufferedImage buffer_thumbnail_image = new BufferedImage(thumbnail_width, thumbnail_height, imgType);
	        Graphics2D graphic = buffer_thumbnail_image.createGraphics();
	            
	        graphic.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
	        graphic.drawImage(buffer_original_image, 0, 0, thumbnail_width, thumbnail_height, null);
	            
	        if(ext.equalsIgnoreCase("jpg")) {
	            writeJpeg(buffer_thumbnail_image, newFileName, 1.0f);
	        } else {
	            File thumb_file_name = new File(newFileName);
	            ImageIO.write(buffer_thumbnail_image, ext.toLowerCase(), thumb_file_name);
	        }
	            
	        graphic.dispose();
	    } catch (Exception e) {
	        e.printStackTrace(System.err);
	        return false;
	    }
	        
	    return true;
	}
	 
	private static String getFileExt(String fileName) { // "abc.txt" -> "txt", not ".txt"
		int i = fileName.lastIndexOf('.');
		int p = Math.max(fileName.lastIndexOf('/'), fileName.lastIndexOf('\\'));

		if (i > p) {
			return fileName.substring(i + 1);
		}

		return null;
	}

	private static void writeJpeg(BufferedImage image, String destFile, float quality) throws IOException {
		ImageWriter writer = null;
		FileImageOutputStream output = null;

		try {
			writer = ImageIO.getImageWritersByFormatName("jpeg").next();

			ImageWriteParam param = writer.getDefaultWriteParam();

			param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
			param.setCompressionQuality(quality);

			output = new FileImageOutputStream(new File(destFile));
			writer.setOutput(output);

			IIOImage iioImage = new IIOImage(image, null, null);
			writer.write(null, iioImage, param);
		} catch (IOException ex) {
			throw ex;
		} finally {
			if (writer != null) {
				writer.dispose();
			}

			if (output != null) {
				output.close();
			}
		}
	}
}
