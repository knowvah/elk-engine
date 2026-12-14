// SPDX-License-Identifier: EPL-2.0
import java.util.*; import java.lang.reflect.*; import org.eclipse.elk.alg.layered.graph.*; import org.eclipse.elk.alg.layered.options.*; import org.eclipse.elk.core.data.*;
public class Bk { static final String P="org.eclipse.elk.alg.layered.p4nodes.bk.";
 static Object f(Object o,String n) throws Exception { Field f=o.getClass().getDeclaredField(n); f.setAccessible(true); return f.get(o);}
 @SuppressWarnings({"unchecked","rawtypes"}) public static void main(String[] a) throws Throwable {
  LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new LayeredMetaDataProvider());
  LGraph g=new LGraph(); g.setProperty(InternalProperties.SPACINGS,new Spacings(g)); int[] sizes={2,3,2}; List<LNode> all=new ArrayList<>(); int li=0;
  for(int k:sizes){Layer l=new Layer(g); l.id=li++; g.getLayers().add(l); for(int i=0;i<k;i++){LNode n=new LNode(g); n.id=all.size(); n.getSize().y=10; n.setLayer(l); all.add(n);}}
  Class<?> AL=Class.forName(P+"BKAlignedLayout"); Class V=Class.forName(P+"BKAlignedLayout$VDirection"), H=Class.forName(P+"BKAlignedLayout$HDirection");
  Constructor<?> c=AL.getDeclaredConstructors()[0]; c.setAccessible(true); Object bal=c.newInstance(g,7,Enum.valueOf(V,"UP"),Enum.valueOf(H,"LEFT"));
  int[] root={3,5,5,3,4,5,6}, align={3,5,1,0,4,2,6};
  for(int i=0;i<7;i++){((LNode[])f(bal,"root"))[i]=all.get(root[i]);((LNode[])f(bal,"align"))[i]=all.get(align[i]);((Double[])f(bal,"innerShift"))[i]=0d;((Double[])f(bal,"blockSize"))[i]=10d;}
  Class<?> NI=Class.forName(P+"NeighborhoodInformation"); Method m=NI.getDeclaredMethod("buildFor",LGraph.class); m.setAccessible(true); Object ni=m.invoke(null,g);
  Class<?> BC=Class.forName(P+"BKCompactor"); Constructor<?> bc=BC.getDeclaredConstructors()[0]; bc.setAccessible(true); Object comp=bc.newInstance(g,ni); Method hc=BC.getDeclaredMethod("horizontalCompaction",AL); hc.setAccessible(true);
  try { hc.invoke(comp,bal); System.out.println("no throw"); } catch (InvocationTargetException e) { Throwable t=e.getCause(); System.out.println(t); for (var s: t.getStackTrace()) if (s.getClassName().contains("bk")) System.out.println("  at "+s); }
  System.out.println("y="+Arrays.toString((Double[])f(bal,"y"))+" shift="+Arrays.toString((Double[])f(bal,"shift"))); } }
