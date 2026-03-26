package com.example.econoflex

import android.content.Context
import android.os.Bundle
import android.text.InputFilter
import android.text.Spanned
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText
import java.util.regex.Pattern

class MainActivity : AppCompatActivity() {

    // Declaração das variáveis
    private lateinit var editAlcool: TextInputEditText
    private lateinit var editGasolina: TextInputEditText
    private lateinit var editConsumoAlcool: TextInputEditText
    private lateinit var editConsumoGasolina: TextInputEditText
    private lateinit var switchModoAvancado: MaterialSwitch
    private lateinit var layoutAvancado: LinearLayout
    private lateinit var btnCalcular: Button
    private lateinit var btnLimpar: Button
    private lateinit var textResultado: TextView
    private lateinit var cardResultado: CardView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicialização dos componentes (vincular com o XML)
        inicializarComponentes()

        // Configurar o clique do botão Calcular
        btnCalcular.setOnClickListener {
            calcularMelhorOpcao()
            esconderTeclado()
        }

        // Configurar o clique do botão Limpar
        btnLimpar.setOnClickListener {
            limparCampos()
        }

        // Configurar o listener para o botão "Concluído" (actionDone) nos teclados
        configurarListenersTeclado()

        // Configurar o Switch do Modo Avançado
        switchModoAvancado.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                layoutAvancado.visibility = View.VISIBLE
            } else {
                layoutAvancado.visibility = View.GONE
                // Limpa os campos específicos do modo avançado ao desativar
                editConsumoAlcool.text?.clear()
                editConsumoGasolina.text?.clear()
            }
        }
    }


    private fun inicializarComponentes() {
        editAlcool = findViewById(R.id.editAlcool)
        editGasolina = findViewById(R.id.editGasolina)
        editConsumoAlcool = findViewById(R.id.editConsumoAlcool)
        editConsumoGasolina = findViewById(R.id.editConsumoGasolina)
        switchModoAvancado = findViewById(R.id.switchModoAvancado)
        layoutAvancado = findViewById(R.id.layoutAvancado)
        btnCalcular = findViewById(R.id.btnCalcular)
        btnLimpar = findViewById(R.id.btnLimpar)
        textResultado = findViewById(R.id.textResultado)
        cardResultado = findViewById(R.id.cardResultado)

        // Aplicando o filtro de caracteres: 3 antes e 2 depois da vírgula
        val filtroPadrao = DecimalDigitsInputFilter(3, 2)
        
        editAlcool.filters = arrayOf(filtroPadrao)
        editGasolina.filters = arrayOf(filtroPadrao)
        editConsumoAlcool.filters = arrayOf(filtroPadrao)
        editConsumoGasolina.filters = arrayOf(filtroPadrao)
    }

    private fun configurarListenersTeclado() {
        val listenerActionDone = TextView.OnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                calcularMelhorOpcao()
                esconderTeclado()
                true
            } else {
                false
            }
        }

        editGasolina.setOnEditorActionListener { v, actionId, event ->
            if (!switchModoAvancado.isChecked) {
                listenerActionDone.onEditorAction(v, actionId, event)
            } else {
                false 
            }
        }
        
        editConsumoGasolina.setOnEditorActionListener(listenerActionDone)
    }

    private fun calcularMelhorOpcao() {
        val precoAlcoolStr = editAlcool.text.toString().replace(",", ".")
        val precoGasolinaStr = editGasolina.text.toString().replace(",", ".")

        if (validarCampos(precoAlcoolStr, precoGasolinaStr)) {
            val precoAlcool = precoAlcoolStr.toDouble()
            val precoGasolina = precoGasolinaStr.toDouble()
            
            var relacaoRendimento = 0.7
            
            if (switchModoAvancado.isChecked) {
                val consumoAlcoolStr = editConsumoAlcool.text.toString().replace(",", ".")
                val consumoGasolinaStr = editConsumoGasolina.text.toString().replace(",", ".")
                
                if (validarCamposAvancados(consumoAlcoolStr, consumoGasolinaStr)) {
                    val cAlcool = consumoAlcoolStr.toDouble()
                    val cGasolina = consumoGasolinaStr.toDouble()
                    relacaoRendimento = cAlcool / cGasolina
                } else {
                    cardResultado.visibility = View.GONE
                    return
                }
            }

            val resultado = precoAlcool / precoGasolina
            cardResultado.visibility = View.VISIBLE

            if (resultado <= relacaoRendimento) {
                textResultado.text = "Abasteça com ÁLCOOL 🌿"
                textResultado.setTextColor(ContextCompat.getColor(this, R.color.verde_econoflex))
                cardResultado.setCardBackgroundColor(ContextCompat.getColor(this, R.color.bg_resultado_alcool))
            } else {
                textResultado.text = "Abasteça com GASOLINA ⛽"
                textResultado.setTextColor(ContextCompat.getColor(this, R.color.amarelo_gasolina_forte))
                cardResultado.setCardBackgroundColor(ContextCompat.getColor(this, R.color.bg_resultado_gasolina))
            }
        } else {
            cardResultado.visibility = View.GONE
        }
    }

    private fun limparCampos() {
        editAlcool.text?.clear()
        editGasolina.text?.clear()
        editConsumoAlcool.text?.clear()
        editConsumoGasolina.text?.clear()
        
        editAlcool.error = null
        editGasolina.error = null
        editConsumoAlcool.error = null
        editConsumoGasolina.error = null
        
        cardResultado.visibility = View.GONE
        switchModoAvancado.isChecked = false
        
        editAlcool.requestFocus()
    }

    private fun validarCampos(pAlcool: String, pGasolina: String): Boolean {
        var camposValidados = true

        val valorAlcool = pAlcool.toDoubleOrNull()
        if (pAlcool.isEmpty() || pAlcool == ".") {
            editAlcool.error = "Digite um valor válido"
            camposValidados = false
        } else if (valorAlcool == null || valorAlcool == 0.0) {
            editAlcool.error = "O preço não pode ser zero"
            camposValidados = false
        }

        val valorGasolina = pGasolina.toDoubleOrNull()
        if (pGasolina.isEmpty() || pGasolina == ".") {
            editGasolina.error = "Digite um valor válido"
            camposValidados = false
        } else if (valorGasolina == null || valorGasolina == 0.0) {
            editGasolina.error = "A gasolina não pode ser zero"
            camposValidados = false
        }

        return camposValidados
    }

    private fun validarCamposAvancados(cAlcool: String, cGasolina: String): Boolean {
        var validos = true
        
        if (cAlcool.isEmpty() || cAlcool.toDoubleOrNull() == 0.0) {
            editConsumoAlcool.error = "Informe o consumo"
            validos = false
        }
        
        if (cGasolina.isEmpty() || cGasolina.toDoubleOrNull() == 0.0) {
            editConsumoGasolina.error = "Informe o consumo"
            validos = false
        }
        
        return validos
    }

    private fun esconderTeclado() {
        val view = this.currentFocus
        if (view != null) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    class DecimalDigitsInputFilter(private val digitsBeforeZero: Int, private val digitsAfterZero: Int) : InputFilter {
        private val mPattern: Pattern = Pattern.compile("[0-9]{0,$digitsBeforeZero}+((\\.|,)[0-9]{0,$digitsAfterZero})?")

        override fun filter(
            source: CharSequence, start: Int, end: Int,
            dest: Spanned, dstart: Int, dend: Int
        ): CharSequence? {
            val newString = dest.subSequence(0, dstart).toString() +
                    source.subSequence(start, end).toString() +
                    dest.subSequence(dend, dest.length).toString()

            val matcher = mPattern.matcher(newString)
            if (!matcher.matches()) {
                return ""
            }
            return null
        }
    }
}
