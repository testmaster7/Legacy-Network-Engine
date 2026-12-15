package net.testmaster7.legacy;

import java.util.ArrayList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import static net.testmaster7.legacy.Engine.*;

final class Panel extends Screen {
    private static final int LILAC=0xffc3a0ff, WHITE=0xfff5f2ff, MUTED=0xffb6b2bf;
    private final Screen parent;
    private ServerData candidate;
    private int x,y;
    private final ArrayList<ServerData> entries = new ArrayList<>();

    Panel(Screen parent) {
        super(Component.literal("Legacy Network Engine"));
        this.parent = parent;
        if (parent instanceof JoinMultiplayerScreen m) {
            var servers = m.getServers();
            for (int i=0; i<servers.size(); i++) entries.add(servers.get(i));
        }
        choose();
    }
    private void choose() {
        var routes = new ArrayList<Settings.Route>();
        for (var info: entries) routes.add(new Settings.Route(info.name,
            info.state()==ServerData.State.SUCCESSFUL ? info.ping : -1));
        int index = prefs.best(routes);
        candidate = index < 0 ? null : entries.get(index);
    }
    @Override protected void init() { x=(width-288)/2; y=(height-162)/2; }
    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
    private void box(GuiGraphics d,int a,int b,int w,int h,int color) {
        d.fill(x+a,y+b,x+a+w,y+b+h,color);
    }
    private void label(GuiGraphics d,String s,int a,int b,int color) {
        d.drawString(font,s,x+a,y+b,color);
    }
    private boolean hit(double mx,double my,int a,int b,int w,int h) {
        return mx>=x+a && mx<x+a+w && my>=y+b && my<y+b+h;
    }
    @Override public void render(GuiGraphics d,int mx,int my,float delta) {
        super.render(d,mx,my,delta);
        box(d,0,0,288,162,0xffa989da);
        box(d,1,1,286,160,0xff15141b);
        for (int i=0;i<4;i++) box(d,13+i*4,21-i*3,3,3+i*3,LILAC);
        label(d,"Legacy Network Engine",36,13,0xffffd458);
        label(d,"X",268,13,hit(mx,my,260,5,24,24)?WHITE:MUTED);
        box(d,13,31,262,1,0xff51475f);
        label(d,"Optimization",13,42,WHITE);
        box(d,247,39,28,14,prefs.enabled?0xff9966de:0xff504c58);
        box(d,prefs.enabled?263:249,41,10,10,WHITE);
        label(d,"Preferred region",13,63,MUTED);
        for(int i=0;i<4;i++) {
            int left=13+67*i;
            String region=Settings.REGIONS.get(i);
            boolean selected=prefs.region.equals(region);
            box(d,left,78,61,22,selected?LILAC:hit(mx,my,left,78,61,22)?0xff514760:0xff33323a);
            if(selected) {
                String s="+ "+region;
                d.drawString(font,s,x+left+(61-font.width(s))/2,y+85,0xff20172b,false);
            } else d.drawCenteredString(font,region,x+left+30,y+85,WHITE);
        }
        String status="Multiplayer: tag saved names ["+prefs.region+"]";
        if(minecraft.player!=null && minecraft.getConnection()!=null) {
            var entry=minecraft.getConnection().getPlayerInfo(minecraft.player.getUUID());
            status=entry==null?"No latency sample":"Server reported ping: "+entry.getLatency()+" ms";
        }
        if(parent instanceof JoinMultiplayerScreen) status="No ready ["+prefs.region+"] server. Wait in list, reopen.";
        if(!prefs.enabled) status="Regional recommendations off";
        if(candidate!=null) {
            box(d,13,106,262,22,hit(mx,my,13,106,262,22)?0xff514760:0xff30293e);
            status="Join "+font.plainSubstrByWidth(candidate.name,156)+"  "+candidate.ping+" ms";
        }
        label(d,prefs.warning.isEmpty()?status:prefs.warning,16,113,candidate==null?MUTED:LILAC);
        box(d,13,133,262,1,0xff51475f);
        label(d,"["+key.getTranslatedKeyMessage().getString()+"] Toggle",13,143,WHITE);
        label(d,"[Esc] Close",211,143,WHITE);
    }
    @Override public boolean mouseClicked(MouseButtonEvent c,boolean twice) {
        if(c.button()!=com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) return false;
        double a=c.x(),b=c.y();
        if(hit(a,b,260,5,24,24)) onClose();
        else if(hit(a,b,242,35,38,22)) { prefs.toggle(); choose(); }
        else if(candidate!=null && parent instanceof JoinMultiplayerScreen m && hit(a,b,13,106,262,22)) {
            net.minecraft.client.gui.screens.ConnectScreen.startConnecting(m, minecraft, net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(candidate.ip), candidate, false, null);
        } else for(int i=0;i<4;i++) if(hit(a,b,13+67*i,78,61,22)) {
            prefs.select(Settings.REGIONS.get(i)); choose();
        }
        return true;
    }
    @Override public boolean keyPressed(KeyEvent input) {
        if(key.matches(input)) {
            if(input.hasShiftDown()) onClose();
            else { prefs.toggle(); choose(); }
            return true;
        }
        return super.keyPressed(input);
    }
}
