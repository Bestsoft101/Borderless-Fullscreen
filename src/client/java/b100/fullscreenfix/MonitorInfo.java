package b100.fullscreenfix;

import static org.lwjgl.sdl.SDLVideo.*;

import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.sdl.SDL_DisplayMode;
import org.lwjgl.sdl.SDL_Rect;
import org.lwjgl.system.MemoryStack;

import com.mojang.blaze3d.platform.Window;

import b100.lib.util.ConfigStringifiable;

public class MonitorInfo implements ConfigStringifiable {
	
	public final int displayID;
	public final int posX;
	public final int posY;
	public final int width;
	public final int height;
	public final float refreshRate;
	
	public MonitorInfo(int displayID, int posX, int posY, int width, int height, float refreshRate) {
		this.displayID = displayID;
		this.posX = posX;
		this.posY = posY;
		this.width = width;
		this.height = height;
		this.refreshRate = refreshRate;
	}
	
	@Override
	public String toConfigString() {
		return "x:" + posX + ";y:" + posY + ";w:" + width + ";h:" + height;
	}

	////////////////////////////////
	
	public static MonitorInfo getMonitorForID(int displayID) {
		SDL_DisplayMode mode = SDL_GetDesktopDisplayMode(displayID);
		
		SDL_Rect rect = SDL_Rect.create();
		SDL_GetDisplayBounds(displayID, rect);
		
		int x = rect.x();
		int y = rect.y();
		int w = mode.w();
		int h = mode.h();
		float refreshRate = mode.refresh_rate();
		return new MonitorInfo(displayID, x, y, w, h, refreshRate);
	}
	
	public static MonitorInfo getMonitorForWindow(Window window, boolean firstUpdate) {
		if(firstUpdate) {
			MonitorInfo last = FullscreenFix.LAST_FULLSCREEN_MONITOR.get();
			if(last != null) {
				FullscreenFix.debugPrint("Using last fullscreen monitor: " + last.toConfigString());
				return last;
			}else {
				FullscreenFix.debugPrint("No last fullscreen monitor to use!");
			}
		}
		return getMonitorForWindow(window.handle());
	}

	public static MonitorInfo getMonitorForWindow(long window) {
		int x, y, w, h;
		try (MemoryStack stack = MemoryStack.stackPush()) {
			IntBuffer i1 = stack.mallocInt(2);
			IntBuffer i2 = stack.mallocInt(2);

			i1.position(0);
			i2.position(0);
			SDL_GetWindowPosition(window, i1, i2);
			
			i1.position(1);
			i2.position(1);
			SDL_GetWindowSize(window, i1, i2);
			
			x = i1.get(0);
			y = i2.get(0);
			w = i1.get(1);
			h = i2.get(1);
		}
		
		return getMonitorAt(x + w / 2, y + h / 2);
	}
	
	public static MonitorInfo getMonitorAt(int x, int y) {
		IntBuffer displayIDs = SDL_GetDisplays();
		
		for(int i = displayIDs.position(); i < displayIDs.limit(); i++) {
			int displayID = displayIDs.get(i);
			
			MonitorInfo info = getMonitorForID(displayID);
			if(x >= info.posX && y >= info.posY && x < info.posX + info.width && y < info.posY + info.height) {
				return info;
			}
		}
		
		return getMonitorForID(SDL_GetPrimaryDisplay());
	}
	
	public static MonitorInfo findMonitor(int x, int y, int width, int height) {
		for(MonitorInfo monitorInfo : getAllMonitors()) {
			if(monitorInfo.posX == x
					&& monitorInfo.posY == y
					&& monitorInfo.width == width
					&& monitorInfo.height == height) {
				return monitorInfo;
			}
		}
		return null;
	}
	
	public static List<MonitorInfo> getAllMonitors() {
		List<MonitorInfo> monitorInfos = new ArrayList<>();

		IntBuffer displayIDs = SDL_GetDisplays();
		
		while(displayIDs.hasRemaining()) {
			int displayID = displayIDs.get();
			
			monitorInfos.add(getMonitorForID(displayID));
		}
		
		return monitorInfos;
	}
	
	public static MonitorInfo fromConfigString(String string) {
		if(string == null) {
			return null;
		}
		
		Integer width = null;
		Integer height = null;
		Integer posX = null;
		Integer posY = null;
		
		String[] split = string.split(";");
		for(int i=0; i < split.length; i++) {
			String[] keyValue = split[i].split(":");
			String key = keyValue[0];
			String value = keyValue[1];
			
			if(key.equals("w")) {
				width = Integer.parseInt(value);
			}else if(key.equals("h")) {
				height = Integer.parseInt(value);
			}else if(key.equals("x")) {
				posX = Integer.parseInt(value);
			}else if(key.equals("y")) {
				posY = Integer.parseInt(value);
			}
		}
		
		List<MonitorInfo> monitorInfos = getAllMonitors();
		for(MonitorInfo info : monitorInfos) {
			if(info.width == width && info.height == height && info.posX == posX && info.posY == posY) {
				return info;
			}
		}
		return null;
	}
	
	public static boolean comparePositionAndSize(MonitorInfo i1, MonitorInfo i2) {
		if(i1 == null || i2 == null) {
			return false;
		}
		if(i1.posX != i2.posX) return false;
		if(i1.posY != i2.posY) return false;
		if(i1.width != i2.width) return false;
		if(i1.height != i2.height) return false;
		return true;
	}

}
