package fr.dylan59991.starling;

final class TabScrollChecks {
    static void run() {
        for(int[] layout:new int[][]{
                {17,9,600},{16,9,600},{10,8,523},{8,6,479},{7,6,479},{5,4,360},{7,5,302}}) {
            int count=layout[0],rows=layout[1],h=layout[2];
            var bar=new TabScroll();
            bar.layout(20,100,200,h,count,rows,0);
            assert bar.first()==0 && bar.end()==rows;
            assert !bar.wheel(19,105,-1) && !bar.wheel(220,105,-1);
            assert !bar.wheel(35,99,-1) && !bar.wheel(35,100+h,-1);
            assert !bar.press(195,155) && !bar.drag(600);
            for(int i=1;i<=count;i++) {
                assert bar.wheel(25,150,-1);
                // Same selection after an automatic refresh must not reset the view.
                bar.layout(20,100,200,h,count,rows,0);
                assert bar.first()==Math.min(i,count-rows);
                assert bar.end()<=count;
            }
            assert bar.press(210,108) && bar.first()==count-rows-1;
            assert bar.press(210,100+h-10) && bar.end()==count;
            assert bar.press(210,100+h-38) && bar.end()==count;
            assert bar.drag(-500) && bar.first()==0;
            assert bar.drag(2000) && bar.end()==count;
            bar.release();
            assert !bar.drag(0);
            assert bar.press(210,125) && bar.first()==0;
            bar.release();
            bar.layout(20,100,200,h,count,rows,count-1);
            assert bar.end()==count;
            bar.layout(20,100,200,h,count-1,rows,0);
            assert bar.first()==0 && bar.end()<=count-1;
        }
        var fixed=new TabScroll();
        fixed.layout(0,0,180,360,4,4,1);
        assert !fixed.wheel(5,55,-1) && !fixed.press(170,55);
        System.out.println("OK: sidebar wheel, arrows, track, drag, bounds, permissions and selection.");
    }
}
