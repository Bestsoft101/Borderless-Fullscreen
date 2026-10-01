package b100.fullscreenfix;

import static org.lwjgl.sdl.SDLVideo.*;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.PointerBuffer;
import org.lwjgl.sdl.SDL_DisplayMode;

import b100.lib.util.ConfigStringifiable;

public class VideoMode implements ConfigStringifiable {
	
	public final SDL_DisplayMode mode;
	
	public VideoMode(SDL_DisplayMode mode) {
		this.mode = mode;
	}

	public static VideoMode parse(String string) {
		string = string.trim();
		if(string.length() == 0) {
			return null;
		}
		
		int x = 0;
		int y = 0;
		int monitorWidth = 0;
		int monitorHeight = 0;
		int width = 0;
		int height = 0;
		float refreshRate = 0;
		
		String[] str = string.split(";");
		for(int i=0; i < str.length; i++) {
			String entry = str[i];
			int j = entry.indexOf(':');
			String key = entry.substring(0, j);
			float value = Integer.parseInt(entry.substring(j + 1));
			
			if(key.equals("x")) {
				x = (int) value;
			}else if(key.equals("y")) {
				y = (int) value;
			}else if(key.equals("monitorWidth")) {
				monitorWidth = (int) value;
			}else if(key.equals("monitorHeight")) {
				monitorHeight = (int) value;
			}else if(key.equals("width")) {
				width = (int) value;
			}else if(key.equals("height")) {
				height = (int) value;
			}else if(key.equals("refreshRate")) {
				refreshRate = value;
			}
		}
		
		MonitorInfo monitor = MonitorInfo.findMonitor(x, y, monitorWidth, monitorHeight);
		if(monitor == null) {
			FullscreenFix.print("Could not find monitor " + monitorWidth + " x " + monitorHeight + " at " + x + ", " + y);
			FullscreenFix.print("Available monitors: ");
			
			for(MonitorInfo info : MonitorInfo.getAllMonitors()) {
				FullscreenFix.print("    " + info.width + " x " + info.height + " at " + info.posX + ", " + info.posY);
			}
			return null;
		}
		
		SDL_DisplayMode vidMode = findMatchingDisplayMode(monitor, width, height, refreshRate);
		if(vidMode == null) {
			FullscreenFix.print("Could not find matching display mode: " + width + " x " + height + " @ " + refreshRate + "hz");
			return null;
		}
		
		return new VideoMode(vidMode);
	}
	
	public static SDL_DisplayMode findMatchingDisplayMode(MonitorInfo monitor, int width, int height, float refreshRate) {
		List<SDL_DisplayMode> modes = getDisplayModes(monitor.displayID);
		for(SDL_DisplayMode mode : modes) {
			if(mode.w() == width && mode.h() == height && mode.refresh_rate() == refreshRate) {
				return mode;
			}
		}
		return null;
	}
	
	public static List<SDL_DisplayMode> getDisplayModes(int displayID) {
		List<SDL_DisplayMode> list = new ArrayList<>();
		PointerBuffer modes = SDL_GetFullscreenDisplayModes(displayID);
		while(modes.hasRemaining()) {
			list.add(SDL_DisplayMode.create(modes.get()));
		}
		return list;
	}
	
	@Override
	public String toString() {
		return mode.w() + " x " + mode.h() + " @ " + mode.refresh_rate() + "hz";
	}

	@Override
	public String toConfigString() {
		MonitorInfo monitorInfo = MonitorInfo.getMonitorForID(mode.displayID());
		return "x:" + monitorInfo.posX
				+ ";y:" + monitorInfo.posY
				+ ";monitorWidth:" + monitorInfo.width
				+ ";monitorHeight:" + monitorInfo.height
				+ ";width:" + mode.w()
				+ ";height:" + mode.h()
				+ ";refreshRate:" + mode.refresh_rate();
	}
	
	public static boolean compare(VideoMode o1, VideoMode o2) {
		if(o1 == null && o2 == null) {
			return true;
		}
		if(o1 == null || o2 == null) {
			return false;
		}
		return o1.mode.equals(o2.mode);
	}
}
