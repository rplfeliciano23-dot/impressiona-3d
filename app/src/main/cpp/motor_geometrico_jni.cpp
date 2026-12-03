#include <jni.h>

#include <iomanip>
#include <sstream>
#include <string>
#include <vector>
#include <cmath>
#include <cstdint>
#include <stdexcept>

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

extern "C" JNIEXPORT jfloatArray JNICALL
Java_com_rplfeliciano_impressiona3d_editor_MotorGeometricoNativo_executarOperacaoBooleana(
    JNIEnv* env,
    jobject /* thiz */,
    jfloatArray verticesAArray,
    jintArray indicesAArray,
    jfloatArray verticesBArray,
    jintArray indicesBArray,
    jint operacao) {
  try {
    using manifold::Manifold;
    using manifold::MeshGL;
    using manifold::OpType;

    if (operacao < 0 || operacao > 2) {
      throw std::invalid_argument("Operação booleana desconhecida.");
    }
    const jsize tamanhoVA = env->GetArrayLength(verticesAArray);
    const jsize tamanhoIA = env->GetArrayLength(indicesAArray);
    const jsize tamanhoVB = env->GetArrayLength(verticesBArray);
    const jsize tamanhoIB = env->GetArrayLength(indicesBArray);
    if (tamanhoVA < 9 || tamanhoVB < 9 || tamanhoVA % 3 != 0 ||
        tamanhoVB % 3 != 0 || tamanhoIA < 3 || tamanhoIB < 3 ||
        tamanhoIA % 3 != 0 || tamanhoIB % 3 != 0) {
      throw std::invalid_argument("As duas malhas precisam conter triângulos XYZ válidos.");
    }
    if (tamanhoVA > 450000 || tamanhoVB > 450000 ||
        tamanhoIA > 450000 || tamanhoIB > 450000) {
      throw std::invalid_argument("As malhas excedem o limite seguro da operação booleana.");
    }

    std::vector<jfloat> verticesA(static_cast<size_t>(tamanhoVA));
    std::vector<jfloat> verticesB(static_cast<size_t>(tamanhoVB));
    std::vector<jint> indicesA(static_cast<size_t>(tamanhoIA));
    std::vector<jint> indicesB(static_cast<size_t>(tamanhoIB));
    env->GetFloatArrayRegion(verticesAArray, 0, tamanhoVA, verticesA.data());
    env->GetFloatArrayRegion(verticesBArray, 0, tamanhoVB, verticesB.data());
    env->GetIntArrayRegion(indicesAArray, 0, tamanhoIA, indicesA.data());
    env->GetIntArrayRegion(indicesBArray, 0, tamanhoIB, indicesB.data());
    if (env->ExceptionCheck()) return nullptr;

    auto construir = [](const std::vector<jfloat>& vertices,
                        const std::vector<jint>& indices) {
      MeshGL mesh;
      mesh.numProp = 3;
      mesh.vertProperties.assign(vertices.begin(), vertices.end());
      mesh.triVerts.reserve(indices.size());
      for (jint indice : indices) {
        if (indice < 0 || static_cast<size_t>(indice) >= vertices.size() / 3) {
          throw std::invalid_argument("A malha referencia um vértice inexistente.");
        }
        mesh.triVerts.push_back(static_cast<uint32_t>(indice));
      }
      for (jfloat valor : vertices) {
        if (!std::isfinite(valor)) {
          throw std::invalid_argument("A malha contém coordenadas não finitas.");
        }
      }
      mesh.Merge();
      Manifold resultado(mesh);
      if (resultado.Status() != Manifold::Error::NoError || resultado.IsEmpty()) {
        throw std::invalid_argument("Uma das malhas não é um sólido fechado válido para operação booleana.");
      }
      return resultado;
    };

    const Manifold a = construir(verticesA, indicesA);
    const Manifold b = construir(verticesB, indicesB);
    const OpType tipo = operacao == 0 ? OpType::Add
                        : operacao == 1 ? OpType::Subtract
                                        : OpType::Intersect;
    const Manifold resultado = a.Boolean(b, tipo);
    if (resultado.Status() != Manifold::Error::NoError) {
      throw std::runtime_error("O motor geométrico não conseguiu concluir a operação.");
    }
    // Um sólido vazio é um resultado geométrico válido, por exemplo na
    // interseção de peças separadas ou na diferença de um sólido por si mesmo.
    // A camada Kotlin decide como apresentar esse resultado sem alterar o projeto.
    if (resultado.IsEmpty()) {
      const jfloat vazio[2] = {0.0f, 0.0f};
      jfloatArray retornoVazio = env->NewFloatArray(2);
      if (retornoVazio == nullptr) return nullptr;
      env->SetFloatArrayRegion(retornoVazio, 0, 2, vazio);
      return retornoVazio;
    }

    const MeshGL malha = resultado.GetMeshGL();
    const size_t quantidadeVertices = malha.NumVert();
    const size_t quantidadeTriangulos = malha.NumTri();
    if (quantidadeVertices == 0 || quantidadeTriangulos == 0 ||
        quantidadeVertices > 150000 || quantidadeTriangulos > 50000) {
      throw std::runtime_error("O resultado excede os limites de geometria do aplicativo.");
    }
    std::vector<jfloat> saida;
    saida.reserve(2 + quantidadeVertices * 3 + quantidadeTriangulos * 3);
    saida.push_back(static_cast<jfloat>(quantidadeVertices));
    saida.push_back(static_cast<jfloat>(quantidadeTriangulos));
    for (size_t i = 0; i < quantidadeVertices; ++i) {
      const size_t offset = i * static_cast<size_t>(malha.numProp);
      saida.push_back(malha.vertProperties[offset]);
      saida.push_back(malha.vertProperties[offset + 1]);
      saida.push_back(malha.vertProperties[offset + 2]);
    }
    for (uint32_t indice : malha.triVerts) {
      saida.push_back(static_cast<jfloat>(indice));
    }
    jfloatArray retorno = env->NewFloatArray(static_cast<jsize>(saida.size()));
    if (retorno == nullptr) return nullptr;
    env->SetFloatArrayRegion(retorno, 0, static_cast<jsize>(saida.size()), saida.data());
    return retorno;
  } catch (const std::exception& erro) {
    jclass excecao = env->FindClass("java/lang/IllegalArgumentException");
    if (excecao != nullptr) env->ThrowNew(excecao, erro.what());
    return nullptr;
  } catch (...) {
    jclass excecao = env->FindClass("java/lang/IllegalStateException");
    if (excecao != nullptr) env->ThrowNew(excecao, "Falha desconhecida na operação booleana.");
    return nullptr;
  }
}
