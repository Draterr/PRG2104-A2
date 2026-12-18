package a2.io

import scala.io.Source
import scala.util.Using

object Io {
  def readFile(path: String):String = {
    Using(Source.fromFile(path)) { source => source.mkString }.getOrElse("")
  }
}
