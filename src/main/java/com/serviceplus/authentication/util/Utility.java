package com.serviceplus.authentication.util;

import static com.serviceplus.authentication.util.ApplicationConstants.STATIC_AUTH_TOKEN;
import static com.serviceplus.authentication.util.SnowflakeIdGenerator.createUniqueIdentifier;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.imageio.ImageIO;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.GsonBuilder;
import com.serviceplus.authentication.Entity.UserSessionObject;
import com.serviceplus.authentication.Entity.UserSessionObject.Roles;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

public class Utility {
	
	public static String SHA256(String plaintext)   {
	    MessageDigest md = null;
	    try {
	        md = MessageDigest.getInstance("SHA-256"); 
	        md.update(plaintext.getBytes("UTF-8")); 
	    } catch (Exception e) {
	        md=null;
	    }

	    StringBuffer ls_sb=new StringBuffer();
	    
	    if(md != null){
	    	 byte raw[] = md.digest(); 
	    	    for(int i=0;i<raw.length;i++)
	    	        ls_sb.append(char2hex(raw[i]));
	    }
	   
	    return ls_sb.toString(); 
	    }
	
		public static String char2hex(byte x)
	
		{
		    char arr[]={
		                  '0','1','2','3',
		                  '4','5','6','7',
		                  '8','9','A','B',
		                  'C','D','E','F'
		                };
	
		    char c[] = {arr[(x & 0xF0)>>4],arr[x & 0x0F]};
		    return (new String(c));
		  }
		
		public static boolean isEmpty(String s) {
			return s == null || "".equals(s.trim());
		}
		
		public static String generateUUID(){
            return createUniqueIdentifier().concat(UUID.randomUUID().toString());
            //return UUID.randomUUID().toString();
		}
		
		public static String AESEncrypt(String content, String authKey) {
			try {
				SecretKeySpec skeySpec = new SecretKeySpec(authKey.getBytes("UTF-8"), "AES");
				Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
				cipher.init(Cipher.ENCRYPT_MODE, skeySpec,new IvParameterSpec(new byte[16]));
				byte[] encrypted = cipher.doFinal(content.getBytes("UTF-8"));
				String finalString = org.apache.commons.codec.binary.Base64.encodeBase64String(encrypted);
				
				return finalString;
			} catch(Exception e) {
				e.printStackTrace();
			}
			return null;
		}
		
		public static String AESDecrypt(String content, String authKey) {
			try {
				SecretKeySpec skeySpec = new SecretKeySpec(authKey.getBytes("UTF-8"), "AES");
				Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
				cipher.init(Cipher.DECRYPT_MODE, skeySpec,new IvParameterSpec(new byte[16]));
				byte[] original = cipher.doFinal(org.apache.commons.codec.binary.Base64.decodeBase64(content));

				return new String(original);
				
			} catch(Exception e) {
				e.printStackTrace();
			}
			return null;
		}
		
		public static String getCookie(HttpServletRequest request, String cookieNm) {
			try {
				Cookie[] cookies = request.getCookies();
				if(cookies!=null) {
					for(Cookie cookie : cookies){
						if(cookieNm.equals(cookie.getName())) {
							return cookie.getValue();
						}
					}
				}
			} catch(Exception e) {
				e.printStackTrace();
			}
			return null;
		}
		

		
		public static Cookie createCookie(String name,String Value,boolean httpflag,boolean secureflag,String sameSite,String path,int maxAge) {
			Cookie cookie = new Cookie(name, Value); 
			cookie.setSecure(secureflag);
			cookie.setAttribute("SameSite", sameSite); 
			cookie.setHttpOnly(httpflag);		
			cookie.setPath(path);
			cookie.setMaxAge(maxAge);
			return cookie;
		}
		public static Cookie createCookie(String name,String Value,boolean httpflag,boolean secureflag,String sameSite,String path) {
			Cookie cookie = new Cookie(name, Value); 
			cookie.setSecure(secureflag);
			cookie.setAttribute("SameSite", sameSite); 
			cookie.setHttpOnly(httpflag);		
			cookie.setPath(path);
			return cookie;
		}

		public static Map<String, String> generateCaptcha() throws IOException {

			int iTotalChars = 6;
			int iHeight = 40;
			int iWidth = 250;
			Font fntStyle1 = new Font("Arial", Font.BOLD, 30);
			final String NUMERIC_STRING = "11111111111111111";
			StringBuilder builder = new StringBuilder();
			int count = iTotalChars;
			while (count-- != 0) {
				int character = (int)(Math.random()*NUMERIC_STRING.length());
				builder.append(NUMERIC_STRING.charAt(character));
			}
			String randChars = builder.toString();
			String sImageCode = (randChars).substring(0, iTotalChars);

			BufferedImage biImage = new BufferedImage(iWidth, iHeight, BufferedImage.TYPE_INT_RGB);
			Graphics2D g2dImage = (Graphics2D) biImage.getGraphics();
			g2dImage.setColor(Color.DARK_GRAY);
			g2dImage.fillRect(0, 0, iWidth, iHeight);
			g2dImage.setFont(fntStyle1);
			for (int i = 0; i < iTotalChars; i++) {
				g2dImage.setColor(Color.WHITE);
				if (i % 2 == 0) {
					g2dImage.drawString(sImageCode.substring(i, i + 1), 25 * i, 24);
				} else {
					g2dImage.drawString(sImageCode.substring(i, i + 1), 25 * i, 35);
				}
			}
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write(biImage, "jpeg", baos);
			byte[] bytes = baos.toByteArray();
			g2dImage.dispose();

			String captcha = Base64.getEncoder().encodeToString(bytes);
			Map<String, String> map = new HashMap<String, String>();
			map.put(sImageCode, captcha);
			return map;

		}

		public static String getClientIpAddr(HttpServletRequest request) {
			String ip = "";
			if (request != null) {
				ip = request.getHeader("X-Forwarded-For");
				if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
					ip = request.getHeader("Proxy-Client-IP");
				}
				if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
					ip = request.getHeader("WL-Proxy-Client-IP");
				}
				if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
					ip = request.getHeader("HTTP_CLIENT_IP");
				}
				if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
					ip = request.getHeader("HTTP_X_FORWARDED_FOR");
				}
				if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
					ip = request.getRemoteAddr();
				}
				if (request.getRemoteAddr().equalsIgnoreCase("127.0.0.1")) {
					try {
						InetAddress ownIP = InetAddress.getLocalHost();
						ip = ownIP.getHostAddress();
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			}
			return ip;
		}
		
		public static Map<String,String> getServicePlusInternalRequestAuth(){
			Map<String,String> headers = new HashMap<>();
			headers.put("_scall", "true");
			headers.put("Atk", ApplicationConstants.STATIC_AUTH_TOKEN);
			return headers;
		}
		
		//Mobile network dynamic IP need to remove IP [Fingerprint JS library]
		public static String createUserIdentifier(HttpServletRequest request) {
			String clientIP = getClientIpAddr(request);
			String userAgent = request.getHeader("User-Agent");		
			return SHA256(userAgent + clientIP);
		}
		
		public static String fetchProfileApiBody(String userId,String params) {
			String body = "query { profile(id: \\\"".concat(userId.toString()).concat("\\\") { ").concat(params).concat(" }}");
			return "{\"query\":\"".concat(body).concat("\"}");
		}
		
		public static String entityToString(Object data) {
			return new GsonBuilder().setDateFormat("yyyy-MM-dd'T'HH:mm:ssZ").create().toJson(data);
		}
		
		public static Object stringToEntity(String data,Class<?> classs) {
			ObjectMapper mapper = new ObjectMapper();
			Object map = null;
			try {
				map = mapper.readValue(data, classs);
				
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}
			return map;
		}

    public static UserSessionObject getSessionObject(String jwt, Long userId, String uuid, List<Roles> roles, String signNo, Integer clcId, String userIdentifier, String emailId, Date lastCheck, Integer locationId, Integer entityId, String locationName, String clcName, String mobileNo, String userName, Integer designationId, Integer entityLevelId, String entityLevelName, String passkey, String tenantId, Integer categoryId, Integer spdiStatus, Boolean approvalRequired, String cugType, boolean instanceAdmin) {

        UserSessionObject user = new UserSessionObject();

        user.setJwt("NA");
        user.setAtk(uuid);
        user.setUserID(userId);
        user.setSignNo(signNo);
        user.setUserIdentifier(userIdentifier);
        user.setEmailId(emailId);
        user.setMobileNo(mobileNo);
        user.setUserName(userName);
        user.setRoles(roles);
        user.setClcId(clcId);
        user.setClcName(clcName);
        user.setLocationId(locationId);
        user.setLocationName(locationName);
        user.setEntityId(entityId);
        user.setEntityLevelId(entityLevelId);
        user.setEntityLevelName(entityLevelName);
        user.setCategoryId(categoryId);
        user.setDesignationId(designationId);
        user.setApprovalRequired(approvalRequired);
        user.setCugType(cugType);
        user.setLastCheck(lastCheck);
        user.setCsrfToken(passkey);
        user.setTenantId(tenantId);
        user.setActive(spdiStatus != null && spdiStatus == 3);
        user.setInstanceAdmin(instanceAdmin);

        return user;
    }
		
		public static boolean isServicePlusInternalCall(HttpServletRequest request) {
			final String _servicepluscall = request.getHeader("_scall");	
			final String atk = request.getHeader("Atk");
			return "true".equals(_servicepluscall) && atk.equals(STATIC_AUTH_TOKEN);
		}
		
		public static String extractServiceName(String url) {
	        if (url != null && url.startsWith("http://")) {
	            int firstSlash = url.indexOf('/', 5);
	            if (firstSlash != -1) {
	                return url.substring(5, firstSlash);
	            }
	            return url.substring(5);
	        }
	        return "unknown-service";
	    }

		public static UserSessionObject getUserSessionDetails(HttpServletRequest request) {
			String user = request.getHeader("USER-DETAILS");
            System.out.println(user);
			if(isEmpty(user))
				return null;
				
			return (UserSessionObject) stringToEntity(user,UserSessionObject.class);
		}
}
