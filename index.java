import processing.serial.*; 
import java.awt.event.KeyEvent; 
import java.io.IOException;

Serial myPort; 

// Variabel Global
String angle="";
String distance="";
String data="";
String noObject;
float pixsDistance;
int iAngle, iDistance;
int index1=0;

void setup() {
 size (1200, 700); 
 smooth();
 
 // --- DEBUGGING STEP 1: LIHAT PORT ---
 printArray(Serial.list()); 
 // Biasanya Serial.list()[0] atau [1]. Cek console di bawah.
 // Jika error, ganti Serial.list()[0] dengan nama port manual seperti "COM3"
 String portName = Serial.list()[0]; 
 myPort = new Serial(this, portName, 9600); 
 
 myPort.bufferUntil('.'); 
}

void draw() {
  fill(98,245,31);
  noStroke();
  fill(0,4); 
  rect(0, 0, width, height-height*0.065); 
  
  fill(98,245,31); 

  drawRadar(); 
  drawLine();
  drawObject();
  drawText();
}

// --- FUNGSI UTAMA PENERIMA DATA (UPDATED) ---
void serialEvent (Serial myPort) { 
  try {
    // Membaca sampai tanda titik
    String dataRaw = myPort.readStringUntil('.');
    
    if (dataRaw != null) {
      // Membersihkan data dari karakter titik dan spasi
      dataRaw = dataRaw.replace(".", "").trim();
      
      // DEBUGGING: Print ke console agar kamu tau datanya masuk
      // println(dataRaw); 
      
      index1 = dataRaw.indexOf(","); 
      
      // Pastikan formatnya benar (harus ada koma)
      if (index1 > 0) {
        angle = dataRaw.substring(0, index1); 
        distance = dataRaw.substring(index1 + 1);
        
        // Konversi
        iAngle = int(angle);
        iDistance = int(distance);
      }
    }
  } catch (Exception e) {
    println("Error membaca data: " + e);
  }
}

void drawRadar() {
  pushMatrix();
  translate(width/2,height-height*0.074); 
  noFill();
  strokeWeight(2);
  stroke(98,245,31);
  // Busur lingkaran
  arc(0,0,(width-width*0.0625),(width-width*0.0625),PI,TWO_PI);
  arc(0,0,(width-width*0.27),(width-width*0.27),PI,TWO_PI);
  arc(0,0,(width-width*0.479),(width-width*0.479),PI,TWO_PI);
  arc(0,0,(width-width*0.687),(width-width*0.687),PI,TWO_PI);
  // Garis sudut
  line(-width/2,0,width/2,0);
  line(0,0,(-width/2)*cos(radians(30)),(-width/2)*sin(radians(30)));
  line(0,0,(-width/2)*cos(radians(60)),(-width/2)*sin(radians(60)));
  line(0,0,(-width/2)*cos(radians(90)),(-width/2)*sin(radians(90)));
  line(0,0,(-width/2)*cos(radians(120)),(-width/2)*sin(radians(120)));
  line(0,0,(-width/2)*cos(radians(150)),(-width/2)*sin(radians(150)));
  line((-width/2)*cos(radians(30)),0,width/2,0);
  popMatrix();
}

void drawObject() {
  pushMatrix();
  translate(width/2,height-height*0.074); 
  strokeWeight(9);
  stroke(255,10,10); // Merah
  
  // Mengubah jarak cm ke pixel
  pixsDistance = iDistance*((height-height*0.1666)*0.025); 
  
  // Batas jarak deteksi (contoh 40cm)
  if(iDistance<40 && iDistance>0){
    // Menggambar titik merah sesuai sudut dan jarak
    line(pixsDistance*cos(radians(iAngle)),-pixsDistance*sin(radians(iAngle)),(width-width*0.505)*cos(radians(iAngle)),-(width-width*0.505)*sin(radians(iAngle)));
  }
  popMatrix();
}

void drawLine() {
  pushMatrix();
  strokeWeight(9);
  stroke(30,250,60);
  translate(width/2,height-height*0.074); 
  line(0,0,(height-height*0.12)*cos(radians(iAngle)),-(height-height*0.12)*sin(radians(iAngle))); 
  popMatrix();
}

void drawText() { 
  pushMatrix();
  if(iDistance>40) {
    noObject = "Out of Range";
  }
  else {
    noObject = "In Range";
  }
  
  fill(0,0,0);
  noStroke();
  rect(0, height-height*0.0648, width, height);
  fill(98,245,31);
  textSize(25);
  
  text("10cm",width-width*0.3854,height-height*0.0833);
  text("20cm",width-width*0.281,height-height*0.0833);
  text("30cm",width-width*0.177,height-height*0.0833);
  text("40cm",width-width*0.0729,height-height*0.0833);
  
  textSize(40);
  text("Object: " + noObject, width-width*0.875, height-height*0.0277);
  text("Angle: " + iAngle +" °", width-width*0.48, height-height*0.0277);
  text("Dist: " + iDistance +" cm", width-width*0.26, height-height*0.0277);
  
  popMatrix(); 
}