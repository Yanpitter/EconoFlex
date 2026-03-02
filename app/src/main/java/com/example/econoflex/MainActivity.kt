package com.example.econoflex // Verifique se o pacote está correto

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import android.text.InputFilter
import android.text.Spanned
import java.util.regex.Pattern
class MainActivity : AppCompatActivity() {

    // Declaração das variáveis
    private lateinit var editAlcool: TextInputEditText
    private lateinit var editGasolina: TextInputEditText
    private lateinit var btnCalcular: Button
    private lateinit var textResultado: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicialização dos componentes (vincular com o XML)
        inicializarComponentes()

        // Configurar o clique do botão Calcular (RF03)
        btnCalcular.setOnClickListener {
            calcularMelhorOpcao()
            esconderTeclado() // Melhoria de Usabilidade
        }
    }

    private fun inicializarComponentes() {
        editAlcool = findViewById(R.id.editAlcool)
        editGasolina = findViewById(R.id.editGasolina)
        btnCalcular = findViewById(R.id.btnCalcular)
        textResultado = findViewById(R.id.textResultado)

        // aplicando o filtro de caracteres após a virgula
        editAlcool.filters = arrayOf(DecimalDigitsInputFilter(3))
        editGasolina.filters = arrayOf(DecimalDigitsInputFilter(3))
    }

    private fun calcularMelhorOpcao() {

        val precoAlcoolStr = editAlcool.text.toString()
        val precoGasolinaStr = editGasolina.text.toString()

        if (validarCampos(precoAlcoolStr, precoGasolinaStr)) {
            val precoAlcool = precoAlcoolStr.toDouble()
            val precoGasolina = precoGasolinaStr.toDouble()
            val resultado = precoAlcool / precoGasolina

            textResultado.visibility = View.VISIBLE

            if (resultado <= 0.7) {
                textResultado.text = "Abasteça com ÁLCOOL"
                textResultado.setTextColor(getColor(R.color.white))
                textResultado.background.setTint(getColor(R.color.verde_escuro))
            } else {
                textResultado.text = "Abasteça com GASOLINA"
                textResultado.setTextColor(getColor(R.color.white))
                textResultado.background.setTint(getColor(R.color.amarelo_gasolina))
            }
        }


    }

    private fun validarCampos(pAlcool: String, pGasolina: String): Boolean {
        var camposValidados = true

        if (pAlcool.isEmpty()) {
            editAlcool.error = "Digite o preço do álcool"
            camposValidados = false
        }

        if (pGasolina.isEmpty()) {
            editGasolina.error = "Digite o preço da gasolina"
            camposValidados = false
        }

        return camposValidados
    }


    // Função auxiliar para esconder o teclado após clicar no botão
    private fun esconderTeclado() {
        val view = this.currentFocus
        if (view != null) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    class DecimalDigitsInputFilter(digitsAfterZero: Int) : InputFilter {
        // Cria um padrão: Aceita números, ponto ou vírgula, e até "digitsAfterZero" casas decimais
        private val mPattern: Pattern = Pattern.compile("[0-9]*+((\\.|,)[0-9]{0," + (digitsAfterZero - 1) + "})?")

        override fun filter(
            source: CharSequence, start: Int, end: Int,
            dest: Spanned, dstart: Int, dend: Int
        ): CharSequence? {
            // Monta como o texto FICARIA se a gente deixasse o usuário digitar
            val newString = dest.subSequence(0, dstart).toString() +
                    source.subSequence(start, end).toString() +
                    dest.subSequence(dend, dest.length).toString()

            // Verifica se esse novo texto obedece a regra
            val matcher = mPattern.matcher(newString)
            if (!matcher.matches()) {
                return "" // Se não obedecer, retorna vazio (BLOQUEIA a digitação)
            }
            return null // Se obedecer, deixa passar (null significa "aceite o original")
        }
    }
}