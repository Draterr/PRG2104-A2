package a2.io

import scala.io.Source
import scala.util.{Try,Using}

/** Singleton Io object for io related helper functions */
object Io {
  /** Tries to read a file form a path*/
  def readFile(path: String):Try[String] = {
    Using(Source.fromFile(path)) { source => source.mkString }
  }
}
