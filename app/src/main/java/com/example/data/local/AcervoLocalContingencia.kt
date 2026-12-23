package com.example.data.local

import com.example.domain.calendar.CalendarioLiturgicoCalculator
import com.example.domain.model.DataCivil
import com.example.domain.model.LeituraItem
import com.example.domain.model.LiturgiaDia
import com.example.domain.model.OracaoTradicional
import com.example.domain.model.OracoesLiturgicas
import com.example.domain.model.TipoLeitura

/**
 * Provides bundled fallback liturgical texts matched to the computed Roman Catholic liturgical season
 * when the device is offline and has not yet synchronized that specific date from the remote feed.
 */
object AcervoLocalContingencia {

    fun gerarLiturgiaFallback(data: DataCivil): LiturgiaDia {
        val info = CalendarioLiturgicoCalculator.infoParaData(data)
        val isDomingo = data.dayOfWeekSundayZero() == 0

        val (primeira, salmo, segunda, evangelho, oracoes) = when (info.tempo) {
            "Tempo do Advento" -> pacoteAdvento(isDomingo)
            "Tempo do Natal" -> pacoteNatal(isDomingo)
            "Tempo da Quaresma", "Tríduo Pascal" -> pacoteQuaresma(isDomingo)
            "Tempo Pascal" -> pacotePascoa(isDomingo)
            else -> pacoteTempoComum(isDomingo)
        }

        val leituras = buildList {
            add(primeira)
            add(salmo)
            if (segunda != null) add(segunda)
            add(evangelho)
        }

        val titulo = info.celebracaoDestaque ?: "${info.tempo} · ${data.toDisplayShort()}"

        return LiturgiaDia(
            dataIso = data.toIso(),
            tituloCelebracao = titulo,
            tempoLiturgico = info.tempo,
            cor = info.cor,
            leituras = leituras,
            oracoes = oracoes,
            fonte = "Acervo local de contingência (sincronize para a edição do dia)",
            atualizadoEmMillis = System.currentTimeMillis(),
            isFallbackLocal = true
        )
    }

    private data class PacoteLiturgico(
        val primeira: LeituraItem,
        val salmo: LeituraItem,
        val segunda: LeituraItem?,
        val evangelho: LeituraItem,
        val oracoes: OracoesLiturgicas
    )

    private fun pacoteAdvento(isDomingo: Boolean) = PacoteLiturgico(
        primeira = LeituraItem(
            tipo = TipoLeitura.PRIMEIRA_LEITURA,
            rotulo = "1ª Leitura",
            referencia = "Is 40,1-5.9-11",
            titulo = "Leitura do Livro do Profeta Isaías",
            texto = "1 Consolai o meu povo, consolai-o! diz o vosso Deus. 2 Falai ao coração de Jerusalém e dizei em alta voz que sua servidão acabou e sua culpa foi perdoada.\n\n3 Uma voz clama: “Abri no deserto um caminho para o Senhor, traçai reta na estepe uma estrada para o nosso Deus! 4 Seja aterrado todo vale, e rebaixados todos os montes e colinas; torne-se plano o terreno acidentado e nivelados os declives.\n\n5 Então a glória do Senhor se manifestará, e todos os seres humanos verão juntos o que a boca do Senhor prometeu”. 9 Sobe a um alto monte, tu que trazes a boa-nova a Sião; ergue a voz com força, tu que anuncias a boa-nova a Jerusalém; não temas! Dize às cidades de Judá: “Eis o vosso Deus!”\n\n11 Como um pastor, ele apascenta o rebanho, reúne, com a força dos braços, os cordeiros e carrega-os ao colo; ele mesmo tange as ovelhas-mães."
        ),
        salmo = LeituraItem(
            tipo = TipoLeitura.SALMO_RESPONSORIAL,
            rotulo = "Salmo Responsorial",
            referencia = "Sl 84(85),9ab-10.11-12.13-14",
            titulo = "Salmo 84(85)",
            refrao = "Mostrai-nos, ó Senhor, vossa bondade, e a vossa salvação nos concedei!",
            texto = "— Quero ouvir o que o Senhor irá falar: é a paz que ele vai anunciar; a paz para o seu povo e seus amigos, para os que voltam ao Senhor seu coração. Está perto a salvação dos que o temem, e a glória habitará em nossa terra.\n\n— A verdade e o amor se encontrarão, a justiça e a paz se abraçarão; da terra brotará a fidelidade, e a justiça olhará dos altos céus.\n\n— O Senhor nos dará tudo o que é bom, e a nossa terra nos dará suas colheitas; a justiça andará na sua frente e a salvação há de seguir os passos seus."
        ),
        segunda = if (isDomingo) LeituraItem(
            tipo = TipoLeitura.SEGUNDA_LEITURA,
            rotulo = "2ª Leitura",
            referencia = "Fl 4,4-7",
            titulo = "Leitura da Carta de São Paulo aos Filipenses",
            texto = "Irmãos: 4 Alegrai-vos sempre no Senhor. Repito: alegrai-vos! 5 Que a vossa bondade seja conhecida de todos os homens. O Senhor está próximo! 6 Não vos preocupeis com coisa alguma, mas, em toda ocasião, apresentai a Deus os vossos pedidos, em orações e súplicas, acompanhadas de ação de graças.\n\n7 E a paz de Deus, que ultrapassa todo entendimento, guardará os vossos corações e pensamentos em Cristo Jesus."
        ) else null,
        evangelho = LeituraItem(
            tipo = TipoLeitura.EVANGELHO,
            rotulo = "Evangelho",
            referencia = "Lc 1,39-45",
            titulo = "Proclamação do Evangelho de Jesus Cristo segundo Lucas",
            texto = "39 Naqueles dias, Maria partiu para a região montanhosa, dirigindo-se, apressadamente, a uma cidade da Judeia. 40 Entrou na casa de Zacarias e cumprimentou Isabel.\n\n41 Quando Isabel ouviu a saudação de Maria, a criança pulou no seu ventre e Isabel ficou cheia do Espírito Santo. 42 Com um grande grito, exclamou: “Bendita és tu entre as mulheres e bendito é o fruto do teu ventre! 43 Como posso merecer que a mãe do meu Senhor me venha visitar?\n\n44 Logo que a tua saudação chegou aos meus ouvidos, a criança pulou de alegria no meu ventre. 45 Bem-aventurada aquela que acreditou, porque será cumprido o que o Senhor lhe prometeu”."
        ),
        oracoes = OracoesLiturgicas(
            antifonaEntrada = "Destilai, ó céus, do alto o orvalho, e as nuvens chovam o Justo; abra-se a terra e germine o Salvador.",
            coleta = "Ó Deus, que nos alegrais cada ano com a expectativa da nossa redenção, concedei que acolhamos com fé vosso Filho único como nosso Redentor, e contemplemos sem temor sua vinda gloriosa como Juiz. Por nosso Senhor Jesus Cristo, vosso Filho, que é Deus, e convosco vive e reina, na unidade do Espírito Santo, por todos os séculos dos séculos. Amém.",
            oferendas = "Aceitai, ó Senhor, estas oferendas que vos apresentamos, e transformai-as no sacramento da nossa salvação.",
            antifonaComunhao = "Eis que a Virgem conceberá e dará à luz um filho; e lhe porão o nome de Emanuel.",
            comunhao = "Alimentados pelo pão celeste, nós vos pedimos, ó Deus, que nos ensineis a julgar com sabedoria os bens terrenos e a amar os bens do céu."
        )
    )

    private fun pacoteNatal(isDomingo: Boolean) = PacoteLiturgico(
        primeira = LeituraItem(
            tipo = TipoLeitura.PRIMEIRA_LEITURA,
            rotulo = "1ª Leitura",
            referencia = "Is 9,1-6",
            titulo = "Leitura do Livro do Profeta Isaías",
            texto = "1 O povo que andava nas trevas viu uma grande luz; sobre os que habitavam uma região tenebrosa resplandeceu uma luz. 2 Multiplicastes a alegria, aumentastes a felicidade; alegram-se diante de vós como os que se alegram na colheita.\n\n5 Porque nasceu para nós um menino, foi-nos dado um filho; ele traz aos ombros a marca da realeza; o nome que lhe foi dado é: Conselheiro admirável, Deus forte, Pai dos tempos futuros, Príncipe da paz. 6 Grande será o seu reino e a paz não terá fim."
        ),
        salmo = LeituraItem(
            tipo = TipoLeitura.SALMO_RESPONSORIAL,
            rotulo = "Salmo Responsorial",
            referencia = "Sl 95(96),1-2a.2b-3.11-12.13",
            titulo = "Salmo 95(96)",
            refrao = "Hoje nasceu para nós o Salvador, que é Cristo, o Senhor!",
            texto = "— Cantai ao Senhor Deus um canto novo, cantai ao Senhor Deus, ó terra inteira! Cantai e bendizei seu santo nome!\n\n— Dia após dia anunciai sua salvação, manifestai a sua glória entre as nações, e entre os povos do universo seus prodígios!\n\n— O céu se rejubile e exulte a terra, aplauda o mar com o que vive em suas águas; os campos com seus frutos rejubilem e exultem as florestas e as matas."
        ),
        segunda = if (isDomingo) LeituraItem(
            tipo = TipoLeitura.SEGUNDA_LEITURA,
            rotulo = "2ª Leitura",
            referencia = "Tt 2,11-14",
            titulo = "Leitura da Carta de São Paulo a Tito",
            texto = "Caríssimo: 11 A graça de Deus se manifestou trazendo salvação para todos os homens. 12 Ela nos ensina a abandonar a impiedade e as paixões mundanas e a viver neste mundo com equilíbrio, justiça e piedade, 13 aguardando a feliz esperança e a manifestação da glória do nosso grande Deus e Salvador, Jesus Cristo."
        ) else null,
        evangelho = LeituraItem(
            tipo = TipoLeitura.EVANGELHO,
            rotulo = "Evangelho",
            referencia = "Jo 1,1-5.9-14",
            titulo = "Proclamação do Evangelho de Jesus Cristo segundo João",
            texto = "1 No princípio era a Palavra, e a Palavra estava com Deus; e a Palavra era Deus. 4 Nela estava a vida, e a vida era a luz dos homens. 5 E a luz brilha nas trevas, e as trevas não conseguiram dominá-la.\n\n9 A Palavra era a luz verdadeira que ilumina todo homem. 14 E a Palavra se fez carne e habitou entre nós. E nós contemplamos a sua glória, glória que recebe do Pai como Filho unigênito, cheio de graça e de verdade."
        ),
        oracoes = OracoesLiturgicas(
            antifonaEntrada = "Nasceu para nós um menino e um filho nos foi dado; sobre seus ombros repousa a soberania.",
            coleta = "Ó Deus, que fizestes resplandecer esta santa luz com a claridade da verdadeira fé, concedei que possamos contemplar na eternidade a glória de Jesus Cristo, vosso Filho. Amém.",
            comunhao = "Concedei-nos, ó Deus, que celebramos com alegria o nascimento do vosso Filho, participar da plenitude da sua vida divina."
        )
    )

    private fun pacoteQuaresma(isDomingo: Boolean) = PacoteLiturgico(
        primeira = LeituraItem(
            tipo = TipoLeitura.PRIMEIRA_LEITURA,
            rotulo = "1ª Leitura",
            referencia = "Jl 2,12-18",
            titulo = "Leitura da Profecia de Joel",
            texto = "12 Agora, diz o Senhor, voltai para mim de todo o vosso coração, com jejuns, lágrimas e gemidos de luto. 13 Rasgai o coração, e não as vestes; e voltai para o Senhor, vosso Deus; ele é benigno e compassivo, paciente e cheio de misericórdia, inclinado a perdoar o castigo."
        ),
        salmo = LeituraItem(
            tipo = TipoLeitura.SALMO_RESPONSORIAL,
            rotulo = "Salmo Responsorial",
            referencia = "Sl 50(51),3-4.5-6a.12-13.14.17",
            titulo = "Salmo 50(51)",
            refrao = "Misericórdia, ó Senhor, pois pecamos!",
            texto = "— Tende piedade, ó meu Deus, misericórdia! Na imensidão de vosso amor, purificai-me! Lavai-me todo inteiro do pecado, e apagai completamente a minha culpa!\n\n— Criai em mim um coração que seja puro, dai-me de novo um espírito decidido. Ó Senhor, não me afasteis de vossa face, nem retireis de mim o vosso Santo Espírito!"
        ),
        segunda = if (isDomingo) LeituraItem(
            tipo = TipoLeitura.SEGUNDA_LEITURA,
            rotulo = "2ª Leitura",
            referencia = "2Cor 5,20-6,2",
            titulo = "Leitura da Segunda Carta de São Paulo aos Coríntios",
            texto = "Irmãos: Em nome de Cristo suplicamo-vos: deixai-vos reconciliar com Deus. Eis agora o momento favorável, eis agora o dia da salvação!"
        ) else null,
        evangelho = LeituraItem(
            tipo = TipoLeitura.EVANGELHO,
            rotulo = "Evangelho",
            referencia = "Mt 6,1-6.16-18",
            titulo = "Proclamação do Evangelho de Jesus Cristo segundo Mateus",
            texto = "Naquele tempo, disse Jesus aos seus discípulos: 1 “Ficai atentos para não praticar a vossa justiça na frente dos homens, só para serdes vistos por eles. 6 Quando tu orares, entra no teu quarto, fecha a porta e reza ao teu Pai que está oculto. E o teu Pai, que vê no que está oculto, te dará a recompensa”."
        ),
        oracoes = OracoesLiturgicas(
            coleta = "Concedei-nos, ó Deus todo-poderoso, que pela observância fiel da Quaresma cresçamos no conhecimento do mistério de Cristo e lhe correspondamos por uma vida digna. Amém."
        )
    )

    private fun pacotePascoa(isDomingo: Boolean) = PacoteLiturgico(
        primeira = LeituraItem(
            tipo = TipoLeitura.PRIMEIRA_LEITURA,
            rotulo = "1ª Leitura",
            referencia = "At 2,14a.22-33",
            titulo = "Leitura dos Atos dos Apóstolos",
            texto = "Naqueles dias, Pedro, de pé com os onze apóstolos, levantou a voz e falou à multidão: “Este Jesus, Deus o ressuscitou, e disso todos nós somos testemunhas!”"
        ),
        salmo = LeituraItem(
            tipo = TipoLeitura.SALMO_RESPONSORIAL,
            rotulo = "Salmo Responsorial",
            referencia = "Sl 117(118),1-2.16ab-17.22-23",
            titulo = "Salmo 117(118)",
            refrao = "Este é o dia que o Senhor fez para nós: alegremo-nos e nele exultemos!",
            texto = "— Dai graças ao Senhor, porque ele é bom! “Eterna é a sua misericórdia!” A casa de Israel agora o diga: “Eterna é a sua misericórdia!”\n\n— A pedra que os pedreiros rejeitaram tornou-se agora a pedra angular. Pelo Senhor é que foi feito tudo isso: que maravilhas ele fez a nossos olhos!"
        ),
        segunda = if (isDomingo) LeituraItem(
            tipo = TipoLeitura.SEGUNDA_LEITURA,
            rotulo = "2ª Leitura",
            referencia = "Cl 3,1-4",
            titulo = "Leitura da Carta de São Paulo aos Colossenses",
            texto = "Irmãos: Se ressuscitastes com Cristo, esforçai-vos por alcançar as coisas do alto, onde está Cristo, sentado à direita de Deus."
        ) else null,
        evangelho = LeituraItem(
            tipo = TipoLeitura.EVANGELHO,
            rotulo = "Evangelho",
            referencia = "Jo 20,19-23",
            titulo = "Proclamação do Evangelho de Jesus Cristo segundo João",
            texto = "19 Ao anoitecer daquele dia, o primeiro da semana, estando fechadas as portas do lugar onde os discípulos se encontravam, Jesus entrou e pôs-se no meio deles. Disse: “A paz esteja convosco!”\n\n20 Dito isso, mostrou-lhes as mãos e o lado. Os discípulos então se alegraram por verem o Senhor."
        ),
        oracoes = OracoesLiturgicas(
            coleta = "Ó Deus, que pela ressurreição do vosso Filho nos restituístes à vida eterna, elevai o coração dos vossos fiéis para as alegrias do céu. Amém."
        )
    )

    private fun pacoteTempoComum(isDomingo: Boolean) = PacoteLiturgico(
        primeira = LeituraItem(
            tipo = TipoLeitura.PRIMEIRA_LEITURA,
            rotulo = "1ª Leitura",
            referencia = "1Cor 13,1-13",
            titulo = "Leitura da Primeira Carta de São Paulo aos Coríntios",
            texto = "4 A caridade é paciente, a caridade é bondosa. Não tem inveja. A caridade não é orgulhosa. Não é arrogante. 7 Tudo desculpa, tudo crê, tudo espera, tudo suporta.\n\n13 Agora, portanto, permanecem fé, esperança, caridade, as três coisas. A maior delas, porém, é a caridade."
        ),
        salmo = LeituraItem(
            tipo = TipoLeitura.SALMO_RESPONSORIAL,
            rotulo = "Salmo Responsorial",
            referencia = "Sl 22(23),1-3a.3b-4.5.6",
            titulo = "Salmo 22(23)",
            refrao = "O Senhor é o pastor que me conduz; não me falta coisa alguma.",
            texto = "— Pelos prados e campinas verdejantes ele me leva a descansar. Para as águas repousantes me encaminha, e restaura as minhas forças.\n\n— Mesmo que eu passe pelo vale tenebroso, nenhum mal eu temerei; estais comigo com bastão e com cajado, eles me dão a segurança!"
        ),
        segunda = if (isDomingo) LeituraItem(
            tipo = TipoLeitura.SEGUNDA_LEITURA,
            rotulo = "2ª Leitura",
            referencia = "Ef 4,1-6",
            titulo = "Leitura da Carta de São Paulo aos Efésios",
            texto = "Irmãos: Exorto-vos a viver de maneira digna da vocação à qual fostes chamados, com toda humildade e mansidão, com paciência, suportando-vos uns aos outros no amor."
        ) else null,
        evangelho = LeituraItem(
            tipo = TipoLeitura.EVANGELHO,
            rotulo = "Evangelho",
            referencia = "Mt 5,1-12a",
            titulo = "Proclamação do Evangelho de Jesus Cristo segundo Mateus",
            texto = "1 Vendo a multidão, Jesus subiu ao monte. 3 “Bem-aventurados os pobres em espírito, porque deles é o Reino dos Céus. 4 Bem-aventurados os aflitos, porque serão consolados. 9 Bem-aventurados os que promovem a paz, porque serão chamados filhos de Deus”."
        ),
        oracoes = OracoesLiturgicas(
            coleta = "Ó Deus, força daqueles que esperam em vós, atendei com bondade as nossas preces, e concedei-nos o auxílio da vossa graça para viver segundo os vossos mandamentos. Amém."
        )
    )
}

object OracoesCatalogo {
    val tradicionais: List<OracaoTradicional> = listOf(
        OracaoTradicional(
            id = "pai_nosso",
            titulo = "Pai-Nosso",
            subtitulo = "Oração do Senhor",
            texto = "Pai nosso que estais nos céus, santificado seja o vosso nome; venha a nós o vosso Reino; seja feita a vossa vontade, assim na terra como no céu.\n\nO pão nosso de cada dia nos dai hoje; perdoai-nos as nossas ofensas, assim como nós perdoamos a quem nos tem ofendido; e não nos deixeis cair em tentação, mas livrai-nos do mal. Amém."
        ),
        OracaoTradicional(
            id = "ave_maria",
            titulo = "Ave-Maria",
            subtitulo = "Saudação Angélica",
            texto = "Ave Maria, cheia de graça, o Senhor é convosco, bendita sois vós entre as mulheres e bendito é o fruto do vosso ventre, Jesus.\n\nSanta Maria, Mãe de Deus, rogai por nós, pecadores, agora e na hora da nossa morte. Amém."
        ),
        OracaoTradicional(
            id = "gloria",
            titulo = "Glória ao Pai",
            subtitulo = "Doxologia Menor",
            texto = "Glória ao Pai e ao Filho e ao Espírito Santo. Como era no princípio, agora e sempre. Amém."
        ),
        OracaoTradicional(
            id = "salve_rainha",
            titulo = "Salve Rainha",
            subtitulo = "Antífona Mariana",
            texto = "Salve, Rainha, Mãe de misericórdia, vida, doçura e esperança nossa, salve! A vós bradamos, os degredados filhos de Eva; a vós suspiramos, gemendo e chorando neste vale de lágrimas.\n\nEia, pois, advogada nossa, esses vossos olhos misericordiosos a nós volvei; e, depois deste desterro, nos mostrai Jesus, bendito fruto do vosso ventre. Ó clemente, ó piedosa, ó doce sempre Virgem Maria. Rogai por nós, Santa Mãe de Deus, para que sejamos dignos das promessas de Cristo. Amém."
        ),
        OracaoTradicional(
            id = "angelus",
            titulo = "Ângelus",
            subtitulo = "Devoção tradicional",
            texto = "V. O Anjo do Senhor anunciou a Maria.\nR. E ela concebeu do Espírito Santo.\n\nV. Eis aqui a serva do Senhor.\nR. Faça-se em mim segundo a vossa palavra.\n\nV. E o Verbo se fez carne.\nR. E habitou entre nós.\n\nOremos: Infundi, Senhor, nós vos pedimos, a vossa graça em nossas almas, para que nós, que pela anunciação do Anjo conhecemos a encarnação de Cristo, vosso Filho, pela sua paixão e morte na cruz, alcancemos a glória da ressurreição. Pelo mesmo Cristo, Senhor nosso. Amém."
        ),
        OracaoTradicional(
            id = "credo",
            titulo = "Credo Apostólico",
            subtitulo = "Profissão de Fé",
            texto = "Creio em Deus Pai todo-poderoso, criador do céu e da terra; e em Jesus Cristo, seu único Filho, nosso Senhor; que foi concebido pelo poder do Espírito Santo; nasceu da Virgem Maria, padeceu sob Pôncio Pilatos, foi crucificado, morto e sepultado; desceu à mansão dos mortos; ressuscitou ao terceiro dia; subiu aos céus, está sentado à direita de Deus Pai todo-poderoso, donde há de vir a julgar os vivos e os mortos.\n\nCreio no Espírito Santo, na santa Igreja Católica, na comunhão dos santos, na remissão dos pecados, na ressurreição da carne, na vida eterna. Amém."
        ),
        OracaoTradicional(
            id = "antes_leitura",
            titulo = "Antes da Leitura Bíblica",
            subtitulo = "Lectio Divina",
            texto = "Enviai, Senhor, o vosso Espírito Santo para iluminar a minha mente e abrir o meu coração. Fazei que a vossa Palavra penetre em minha vida, cure as minhas feridas e me conduza sempre ao encontro de Jesus Cristo, vosso Filho, Caminho, Verdade e Vida. Amém."
        ),
        OracaoTradicional(
            id = "ato_contricao",
            titulo = "Ato de Contrição",
            subtitulo = "Oração penitencial",
            texto = "Meu Deus, eu me arrependo de todo o coração de vos ter ofendido, porque sois tão bom e amável. Prometo, com a vossa graça, esforçar-me para ser melhor e fugir das ocasiões de pecado. Meu Jesus, misericórdia!"
        )
    )
}
