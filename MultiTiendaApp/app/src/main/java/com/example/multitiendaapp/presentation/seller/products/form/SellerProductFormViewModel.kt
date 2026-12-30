package com.example.multitiendaapp.presentation.seller.products.form

import android.content.ContentResolver
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multitiendaapp.core.model.Category
import com.example.multitiendaapp.domain.repository.AuthRepository
import com.example.multitiendaapp.domain.repository.CategoryRepository
import com.example.multitiendaapp.domain.repository.StoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

//Esta viewmodel se encargara de la logica de negocio de la pantalla del formulario para crear o editar un producto,
// o sea de la pantalla SellerProductFormScreen().
// En rigor operar la logica para obtener una imagen desde una url de Firebase Storage y cargarla en la pantalla de la app:

//Creamos un data class donde se guardaran los estados visuales de la pantalla del formulario para crear o editar un producto,
// para ir recomponeindola en caso de que el usuario haga cambios en los campos de texto:
data class SellerProductFormUiState(
    val selectUri: Uri? = null, // Es la ruta de la img seleccionada. Puede ser nula porque inicialmente no hay imagen en la BBDD.
    val storeId: String = "",
    // Es el id de la tienda del vendedor que esta logueado. Es la tienda a la que pertence el producto que vamos a registrar.
    // Este valor no se obtiene manualmente, sino que se obtiene desde FireStore al cargar los datos del vendedor que esta logueado,.
    val selectedCategoryId: String = "", // Es el id de la categoria seleccionada actualmente.
    // Puede ser nula porque inicialmente no hay categoria seleccionada.
    val categories: List<Category> = emptyList(), // Es el estado de la lista de categorias de la tienda del vendedor que esta logueado
//    y se obtiene desde FireStore al cargar los datos del vendedor que esta logueado.
    //    Lo usaremos para llenar el dropdownmenu de seleccion de categorias.
    val categoriesLoading: Boolean = false, // Es el estado de la carga de categorias de la tienda del vendedor que esta logueado.
//    Si es true es porque se esta cargando desde FireStore las categorias de la tienda del vendedor que esta logueado.
    //    Y si es false no se esta cargando o ya se cargaron las categorias.
    val errorMessage: String? = null // Es el estado del mensaje de error que se mostrara en pantalla. Puede ser nulo porque inicialmente no hay error.
// Por si hay errores al cargar las categorias de la tienda del vendedor que esta logueado.
)

//Creamos una sealde interface para los eventos del usuario que se realicen en la pantalla del formulario para crear o editar un producto:
sealed interface SellerProductFormEvent {
    //    Creamos el evento cuando el usuario selecciona una imagen de la galeria:
    data class OnImageSelected(val uri: Uri?) : SellerProductFormEvent

    //    Creamos el evento para limpiar la imagen seleccionada,
    //    por ej cuando el usuario necesita cambiar la imagen seleccionada por otra nueva que le gusto mas.
    //    Entonces habra un boton para eso que llamara a esta fun:
    data object OnClearSelection : SellerProductFormEvent

    //    Creamos un evento para cuando el usuario seleccione una categoria de la lista de categorias de la tienda del vendedor que esta logueado,
    //    en la pantalla SellerProductFormScreen():
    data class OnCategorySelected(
        val categoryId: String // Es el id de la categoria seleccionada.
    ) : SellerProductFormEvent

}

//Creamos otra sealed interface para los efectos colaterales del formulario para crear o editar un producto:
sealed interface SellerProductFormEffect {
    //    Creamos un efecto para mostrar un mensaje en pantalla,
    //    cuando por ej el usuario presione en el boton de crear un nuevo producto, u otra accion que genere un mensaje,
    data class ShowMessage(val message: String) : SellerProductFormEffect
}

//Aca heredamos de ViewModel para sobrevivir a la rotacion de la pantalla, u otras acciones que pueda hacer el usuario,
@HiltViewModel
class SellerProductFormViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository,
// Inyectamos el repositorio de categorias de la tienda del vendedor que esta logueado,
// para obtener las categorias de la tienda del vendedor que esta logueado.
    private val storeRepository: StoreRepository,
// Inyectamos el repositorio de tiendas para obtener el id de la tienda del vendedor que esta logueado.
// Porque cada producto pertence a una sola tienda, y las categorias pertenecen a una sola tienda.
    private val authRepository: AuthRepository
// Inyectamos el repositorio de autenticacion para obtener el id del vendedor que esta logueado y verificar si existe una sesion activa.

) : ViewModel() {
    //    Estado interno de la vista de la pantalla del formulario para crear o editar un producto, solo editable desde este viewmodel:
    private val _uiState = MutableStateFlow(SellerProductFormUiState())

    //    Ahora creamos el estado publico de solo lectura, de la vista de la pantalla del formulario para crear o editar un producto,
//    para mostrar la informacion en la pantalla SellerProductFormScreen():
    val uiState: StateFlow<SellerProductFormUiState> = _uiState.asStateFlow()

    //    Ahora creamos los estados internos de los efectos colaterales del formulario para crear o editar un producto:
    private val _effect = MutableSharedFlow<SellerProductFormEffect>()

    //    Ahora creamos el estado publico de solo lectura de los efectos colaterales del formulario para crear o editar un producto:
    val effect: SharedFlow<SellerProductFormEffect> = _effect.asSharedFlow()

    //    Finalmente creamos la fun central de eventos,
//    que recibe los eventos del usuario que se realicen en la pantalla del formulario para crear o editar un producto:
    fun onEvent(e: SellerProductFormEvent) {
        when (e) {
//            Primero evaluamos si el evento es el de seleccion de imagen de la galeria:
            // Entonces llamamos a la fun que maneja la seleccion de imagen de la galeria,
            // en que recibe la uri de la imagen seleccionada por el usuario:
            is SellerProductFormEvent.OnImageSelected -> {
                onImageSelected(e.uri)
            }

//            Luego evaluamos si el evento es el de limpiar la imagen seleccionada por el usuario.
//            Entonces llamamos a la fun que maneja la limpieza de la imagen seleccionada por el usuario:
            is SellerProductFormEvent.OnClearSelection -> {
                onClearSelectedImage()
            }

//            Luego evaluamos si el evento es el de seleccion de una categoria de la lista de categorias de la tienda del vendedor que esta logueado,
//            Entonces llamamos a la fun onCategorySelected(),
//            que maneja la seleccion de una categoria de la lista de categorias de la tienda del vendedor que esta logueado:
            is SellerProductFormEvent.OnCategorySelected -> {
                onCategorySelected(e.categoryId)
            }
        }
    }

    //    Luego de la fun onEvent, llamamos a init que inicia el viewmodel,
//    que lo primero que hace es cargar las categorias de la tienda del vendedor que esta logueado,
//    pa eso llama a la fun loadCategories():
    init {
        loadCategories()
    }


    //    Creamos una fun para manejar la seleccion de imagen de la galeria, por el usuario.
//    Como parametro recibe la ruta de la imagen seleccionada por el usuario, que puede ser nula:
    private fun onImageSelected(uri: Uri?) {
//   Verificamos que la uri sea nula, por ej si el usuario cancelo la seleccion de imagen:
        if (uri == null) {
//        Lanzamos una corrutina para mostrar un mensaje en pantalla:
            viewModelScope.launch {
                _effect.emit(
                    SellerProductFormEffect.ShowMessage("No has seleccionado ninguna imagen o bien fue cancelada")
                )
            }
            return // Salimos de la fun para que no se ejecute el resto del codigo.
        }

//        Ahora si es que si existe la uri entonces actualizamos el estado interno de la vista de la pantalla del formulario para crear o editar un producto:
        _uiState.update { current ->
//            Aca hacemos una copia del estado interno de la vista de la pantalla del formulario para crear o editar un producto,
            //para poder actualizarlo con la nueva uri seleccionada por el usuario:
            current.copy(
                selectUri = uri // usamos como valor la uri seleccionada por el usuario, que se paso como parametro a la fun.
//            Gracias coil, nos permitira hacer una previsualizacion de la imagen seleccionada por el usuario,
                //para luego poder guardarla en la BBDD de Firestore Storage y luego mostrarla en la app.
            )

        }
    }

    //    Creamos otra fun para borrar la imagen seleccionada por el usuario:
    private fun onClearSelectedImage() {
//        Actualizamos el estado interno de la vista de la pantalla del formulario para crear o editar un producto:
//        Aca hacemos una copia del estado interno de la vista de la pantalla del formulario para crear o editar un producto,
        _uiState.update { current ->
            current.copy(
                selectUri = null // Indicamos al estado que el usuario elimno la imagen de la galeria seleccionada por el usuario.
            )
        }
//    Luego lanzamos una corrutina para mostrar un mensaje en pantalla:
        viewModelScope.launch {
            _effect.emit(
                SellerProductFormEffect.ShowMessage("Imagen eliminada de la seleccion")
            )
        }

    }

//    Creamos una nueva funcion para manejar en la pantalla SellerProductFormScreen() en donde se mostrara la lista de categorias,
//    la seleccion de una categoria de la lista de categorias, por parte del usuario,
//    de la tienda del vendedor que esta logueado:

    private fun onCategorySelected(categoryId: String) {
        _uiState.update { current ->
            current.copy(
                selectedCategoryId = categoryId // Solo modificamos el id de la categoria seleccionada, por el valor que se paso como parametro a la fun.
            )
        }


    }

    //    Creamos fun que carga en la vista de la pantalla del formulario para crear o editar un producto,
    //    las categorias de la tienda del vendedor que esta logueado, desde FireStore.
    //    Esta fun se llama desde el init de la clase:
//    Primero obtenemnos la tienda del usuario que esta logueado, luego consultamos sus categorias y escuchamos los cambios en tiempo real:
    private fun loadCategories() {
//        Creamos una corrutina para actualizar la vista de la pantalla del formulario para crear o editar un producto:
        viewModelScope.launch {
//            Creamos una copia del estado interno de la vista de la pantalla del formulario para crear o editar un producto,
            _uiState.update { current ->
                current.copy(
//                    Aca solo modificamos el estado de la carga de categorias de la tienda del vendedor que esta logueado,
//                    a true:
                    categoriesLoading = true, // O sea se estan cargando categorias de la tienda del vendedor que esta logueado.
                    errorMessage = null // Por si hay un error al cargar las categorias de la tienda del vendedor que esta logueado.
                )
            }
//            Luego obtenemos al usuario que esta logueado, para obtener su id:
            val user = authRepository.getCurrentUser()
            val sellerId = user?.uid // Aca obtenemos el id del usuario que esta logueado.

//            Luego una cond si el usuiario no existe, en que emitimos un mensaje de error en pantalla y salimos de la fun, asi:
            if (sellerId.isNullOrBlank()) {
//                Hacemos una copia del estado interno de la vista de la pantalla del formulario para crear o editar un producto,
                _uiState.update { current ->
                    current.copy(
//                        En esta copia de la pantalla hacemos que el estado de la carga de categorias sea false,
                        categoriesLoading = false,
                        errorMessage = "No hay usuario logueado"
                    )
                }
//                Ademas generamos un efecto colateral para mostrar un mensaje en pantalla:
                _effect.emit(
                    SellerProductFormEffect.ShowMessage("No hay usuario logueado")
                )

                return@launch // Salimos de la fun para que no se ejecute el resto del codigo.

            }
//            Pero si es que el usuario si existe, entonces consultamos sus categorias y escuchamos los cambios en tiempo real:
//            Primero obtenemos la tienda del usuario que esta logueado, para eso usamos el id del usuario que esta logueado:
            storeRepository.getStoreBySeller(sellerId = sellerId)
                .onSuccess { store -> //Si fue exitoso nos devuelve una tienda.
//                    Pero hacemos una cond si el usuario no tiene tienda registrada en la BBDD,
                    // en que emitimos un mensaje de error en pantalla y salimos de la fun, asi:
                    if (store == null) {
//               Hacemos una copia del estado interno de la vista de la pantalla del formulario para crear o editar un producto,
                        _uiState.update { current ->
                            current.copy(
                                categoriesLoading = false,
                                //Como no hay tienda registrada para este usuario,
                                // no se estan cargando categorias de la tienda del vendedor que esta logueado.
                                errorMessage = "No hay tienda registrada para este usuario"
                            )
                        }
                        //    Ademas generamos un efecto colateral para mostrar un mensaje en pantalla:
                        _effect.emit(
                            SellerProductFormEffect.ShowMessage("No hay tienda registrada para este usuario")
                        )
                        return@onSuccess            //Salimos de la fun para que no se ejecute el resto del codigo.
                    }

//    Pero si el usuario si tiene una tienda registrada,
//    entonces actualizamos el estado interno de la vista de la pantalla del formulario para crear o editar un producto:
                    _uiState.update { current ->
                        current.copy(
                            storeId = store.id // Aca obtenemos el id de la tienda del vendedor que esta logueado.
                        )
                    }
//                    Ahora escuchamos las categorias de la tienda del vendedor que esta logueado, en tiempo real:
                    categoryRepository.getCategoriesByStoreFlow(storeId = store.id) // Parametro es el id de la tienda del vendedor que esta logueado.
                        .collect { categories ->
//                        Aca hacemos una copia para actualizar el estado interno de la vista de la pantalla del formulario para crear o editar un producto,
                            _uiState.update { current ->
                                current.copy(
                                    categories = categories, // Aca obtenemos las categorias de la tienda del vendedor que esta logueado.
                                    categoriesLoading = false
                                    // Aca hacemos que el estado de la carga de categorias sea false, porque se cargo las categorias de la tienda del vendedor que esta logueado.
                                )

                            }

                        }


                } // Cierre de onSuccess. Y vemos que pasa si falla la consulta de categorias de la tienda del vendedor que esta logueado:
                .onFailure { error ->
//                Aca hacemos una copia para actualizar el estado interno de la vista de la pantalla del formulario para crear o editar un producto,
                    _uiState.update { current ->
//                    En esta copia dejamos de cargar las categorias de la tienda del vendedor que esta logueado,
                        current.copy(
                            categoriesLoading = false, // Aca hacemos que el estado de la carga de categorias sea false, porque no se cargo las categorias de la tienda del vendedor que esta logueado.
                            errorMessage = error.message
                        )
                    }
                    //    Ademas generamos un efecto colateral para mostrar un mensaje en pantalla:
                    _effect.emit(
                        SellerProductFormEffect.ShowMessage(
                            error.message
                                ?: "Error desconocido al obtener las categorias de la tienda del vendedor que esta logueado"
                        )
                    )//
                }
        }
    }


    //    Ahora creamos una fun para convertir una uri en ByteArray para poder subirla a Firebase Storage.
//    Esto es necesario porque Firebase Storage recibe arreglos de bytes en vez de archivos.
//    En realidad esta fun podra convertir cualquier archivo, ej una imagen, pdf, un video, un audio, etc. a en arreglo de bytes:
    private fun readBytesFromUri(
        contentResolver: ContentResolver, //Este es un objeto que permite a la app acceder a los datos del contenido del dispositivo,
        // es decir, por ej a la galeria de imagenes y otros archivos del dispositivo.
        uri: Uri, // Es la ruta de la img seleccionada desde la galeria. Puede ser nula porque inicialmente no hay imagen en la BBDD.
    ): ByteArray {

        // Ahora creamos una var que es un puente entre la app y el dispositivo, que permite a la app acceder a los datos del dispositivo,.
        val inputStream = contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("No se pudo abrir el archivo seleccionado")
        // Esta val inputStream es un flujo de datos que va leyendo el contenido del archivo seleccionado desde la galeria y lo almacena en un arreglo de bytes.
        // El parametro uri es la ruta de la img seleccionada desde la galeria. Puede ser nula porque inicialmente no hay imagen en la BBDD.
        // Si no se pudo abrir el archivo seleccionado por no encontrar la uri, entonces se lanza una excepcion IllegalArgumentException.

//    Creamos otra var para juntar los bytes del archivo seleccionado desde la galeria:
        return inputStream.use { stream ->
            val bytes = stream.readBytes()
            bytes
            //Aca usamos el metodo readBytes() para leer el contenido del archivo seleccionado (inputStream) desde la galeria,
            //  y lo almacena en un arreglo de bytes que su guarda en la var bytes.


        }

    }

    //    Creamos otra fun para obtener la extension real(jpg, png, webp, etc) del archivo seleccionado desde la galeria:
    private fun getExtensionFromUri(
        contentResolver: ContentResolver, //Este es un objeto que permite a la app acceder a los datos del contenido del dispositivo,
        // es decir, por ej a la galeria de imagenes y otros archivos del dispositivo.
        uri: Uri // Es la ruta de la img seleccionada desde la galeria. Puede ser nula porque inicialmente no hay imagen en la BBDD.
    ): String {
        //Obtenemos el mimetype del archivo seleccionado desde la galeria,
        //el mimetype es el formato del archivo seleccionado desde la galeria, ej imagen, pdf, video, audio, etc.
        //Luego obtenemos la extension del mimetype, que es el formato real del archivo seleccionado desde la galeria,
        // Si es imagen seria por ej: image/jpeg, image/png, etc.
        val mimeType = contentResolver.getType(uri) // Aca obtenemos el mimetype del archivo seleccionado desde la galeria.

        // Luego queremos que nos muestre la extension pero no el mimetype, entonces usamos el metodo substringAfterLast(".")
        val extFromMime: String? =
            MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) // Aca obtenemos la extension del mimetype.

//        Ahora limpiamos y normalizar a minusculas la extension:
        val clean = extFromMime?.trim()?.lowercase()?.removePrefix(".")?: "jpg"
    // O sea si no hay extension, entonces ponemos por defecto la extension como jpg.

//        Ahora cambiamos si viene como jpeg que lo convierta a jpg:
        return if (clean == "jpeg") "jpg" else clean
        //o sea:     image/jpeg lo convierta a image/jpg
        //Pero si es image/png lo mantenga como image/png, etc.

    }


}

