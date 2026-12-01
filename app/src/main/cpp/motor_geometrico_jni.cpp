#include <jni.h>

#include <iomanip>
#include <sstream>
#include <string>

#include "manifold/manifold.h"

extern "C" JNIEXPORT jstring JNICALL
Java_com_rplfeliciano_impressiona3d_editor_MotorGeometricoNativo_executarAutoteste(
    JNIEnv* env,
    jobject /* thiz */) {
  try {
    using manifold::Manifold;
    using manifold::OpType;
    using manifold::vec3;

    // Dois cubos de 10 mm com sobreposição de 5 mm em X.
    const Manifold cuboA = Manifold::Cube(vec3(10.0, 10.0, 10.0), true);
    const Manifold cuboB =
        Manifold::Cube(vec3(10.0, 10.0, 10.0), true)
            .Translate(vec3(5.0, 0.0, 0.0));

    const Manifold uniao = cuboA.Boolean(cuboB, OpType::Add);
    const Manifold diferenca = cuboA.Boolean(cuboB, OpType::Subtract);
    const Manifold intersecao = cuboA.Boolean(cuboB, OpType::Intersect);

    const bool valido =
        uniao.Status() == Manifold::Error::NoError &&
        diferenca.Status() == Manifold::Error::NoError &&
        intersecao.Status() == Manifold::Error::NoError &&
        !uniao.IsEmpty() && !diferenca.IsEmpty() && !intersecao.IsEmpty();

    std::ostringstream resultado;
    resultado << std::fixed << std::setprecision(2);
    resultado << "Manifold 3.5.2 | "
              << (valido ? "OK" : "ERRO")
              << " | uniao=" << uniao.Volume()
              << " mm3 | diferenca=" << diferenca.Volume()
              << " mm3 | intersecao=" << intersecao.Volume()
              << " mm3";

    return env->NewStringUTF(resultado.str().c_str());
  } catch (const std::exception& erro) {
    const std::string mensagem =
        std::string("Falha no motor geometrico: ") + erro.what();
    return env->NewStringUTF(mensagem.c_str());
  } catch (...) {
    return env->NewStringUTF("Falha desconhecida no motor geometrico.");
  }
}
