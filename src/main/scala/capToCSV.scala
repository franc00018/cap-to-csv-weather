/**
  * Created by francois on 16-07-12.
  */
import java.io.{BufferedWriter, File, FileWriter}

import com.google.publicalerts.cap.CapXmlParser
import com.vividsolutions.jts.geom.{Coordinate, GeometryFactory}
import com.vividsolutions.jts.io.WKTWriter

import scala.collection.immutable.IndexedSeq
import scala.io.Source

object capToCSV {
  def main(args: Array[String]) {
    val input_file = args(0)
    val output_file = args(1)

    val filecontents = Source.fromFile(input_file).getLines().mkString

    val parser = new CapXmlParser(false)
    val parsedAlert = parser.parseFrom(filecontents)


    val formattedData = for{
      current_info <- Range(0,parsedAlert.getInfoCount)
      info = parsedAlert.getInfo(current_info)
      current_category <- Range(0,info.getCategoryCount)
      current_responsetype <- Range(0,info.getResponseTypeCount)
      current_eventcode <- Range(0,info.getEventCodeCount)
      current_parameter <- Range(0,info.getParameterCount)
      current_area <- Range(0,info.getAreaCount)
      area = info.getArea(current_area)
      current_polygon <- Range(0,area.getPolygonCount)
      current_geocode <- Range(0,area.getGeocodeCount)
    }
      yield {
        val category = info.getCategory(current_category)
        val responsetype = info.getResponseType(current_responsetype)
        val eventcode = info.getEventCode(current_eventcode)
        val parameter = info.getParameter(current_parameter)
        val polygon = area.getPolygon(current_polygon)
        val geocode = area.getGeocode(current_geocode)
        val polygon_points: IndexedSeq[Coordinate] = for {
          current_point <- Range(0,polygon.getPointCount())
          point = polygon.getPoint(current_point)
          coordinate = new Coordinate(point.getLatitude,point.getLongitude)}
          yield
            {coordinate}
        val geometryfactory = new GeometryFactory()
        val jts_polygon = geometryfactory.createPolygon(polygon_points.toArray)
        val wktwriter = new WKTWriter()

        List(parsedAlert.getIdentifier,
          parsedAlert.getIdentifier,
          parsedAlert.getSender,
          parsedAlert.getSent,
          parsedAlert.getStatus,
          parsedAlert.getMsgType,
          parsedAlert.getSource,
          parsedAlert.getScope,
          info.getLanguage,
          info.getEvent,
          info.getUrgency,
          info.getSeverity,
          info.getCertainty,
          info.getAudience,
          info.getEffective,
          info.getExpires,
          info.getSenderName,
          info.getHeadline,
          info.getDescription,
          info.getInstruction,
          info.getWeb,
          category.getNumber,
          responsetype.getNumber,
          eventcode.getValue,
          eventcode.getValueName,
          parameter.getValue,
          parameter.getValueName,
          area.getAreaDesc,
          wktwriter.write(jts_polygon),
          geocode.getValueName,
          geocode.getValue)
      }

    val output_strings: IndexedSeq[String] = formattedData.map(_.mkString("\t"))

    val file = new File(output_file)
    val bw = new BufferedWriter(new FileWriter(file))
    bw.write(output_strings.mkString("\n"))
    bw.close()
  }
}
