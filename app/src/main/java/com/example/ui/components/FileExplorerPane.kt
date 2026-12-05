package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.database.ProjectFileEntity
import com.example.ui.theme.LocalCodeNovaColors

@Composable
fun FileExplorerPane(
  projectName: String,
  files: List<ProjectFileEntity>,
  activeFileId: String?,
  onSelectFile: (ProjectFileEntity) -> Unit,
  onCreateFile: (parentPath: String) -> Unit,
  onCreateFolder: (parentPath: String) -> Unit,
  onRenameItem: (ProjectFileEntity) -> Unit,
  onDeleteItem: (ProjectFileEntity) -> Unit,
  onImportFile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = LocalCodeNovaColors.current
  val collapsedFolders = remember { mutableStateMapOf<String, Boolean>() }

  val visibleItems =
    remember(files, collapsedFolders.toMap()) {
      files.filter { item ->
        var parent = item.parentPath
        var hidden = false
        while (parent.isNotEmpty()) {
          if (collapsedFolders[parent] == true) {
            hidden = true
            break
          }
          parent = parent.substringBeforeLast('/', "")
        }
        !hidden
      }
    }

  Column(
    modifier = modifier.fillMaxHeight().background(ext.panelBg),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "EXPLORER",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = projectName,
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Row {
        IconButton(
          onClick = { onCreateFile("") },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("explorer_new_file_btn"),
        ) {
          Icon(Icons.Default.NoteAdd, contentDescription = "New File", modifier = Modifier.size(18.dp))
        }
        IconButton(
          onClick = { onCreateFolder("") },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("explorer_new_folder_btn"),
        ) {
          Icon(
            Icons.Default.CreateNewFolder,
            contentDescription = "New Folder",
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(
          onClick = onImportFile,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("explorer_import_file_btn"),
        ) {
          Icon(
            Icons.Default.UploadFile,
            contentDescription = "Import File",
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
      items(visibleItems, key = { it.id }) { item ->
        val depth = if (item.parentPath.isEmpty()) 0 else item.parentPath.count { it == '/' } + 1
        val isSelected = item.id == activeFileId
        val isCollapsed = collapsedFolders[item.path] == true

        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                else ext.panelBg
              )
              .clickable {
                if (item.isFolder) {
                  collapsedFolders[item.path] = !isCollapsed
                } else {
                  onSelectFile(item)
                }
              }
              .padding(start = (10 + depth * 14).dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
              .testTag("explorer_item_${item.name}"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector =
              when {
                item.isFolder && isCollapsed -> Icons.Default.Folder
                item.isFolder -> Icons.Default.FolderOpen
                else -> Icons.Default.Description
              },
            contentDescription = if (item.isFolder) "Folder" else "File",
            tint =
              if (item.isFolder) MaterialTheme.colorScheme.secondary
              else if (isSelected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(17.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = item.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color =
              if (isSelected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          if (item.isFolder) {
            IconButton(
              onClick = { onCreateFile(item.path) },
              modifier = Modifier.size(32.dp),
            ) {
              Icon(Icons.Default.NoteAdd, contentDescription = "Add file to folder", modifier = Modifier.size(15.dp))
            }
          }
          IconButton(
            onClick = { onRenameItem(item) },
            modifier = Modifier.size(32.dp),
          ) {
            Icon(Icons.Default.DriveFileRenameOutline, contentDescription = "Rename", modifier = Modifier.size(15.dp))
          }
          IconButton(
            onClick = { onDeleteItem(item) },
            modifier = Modifier.size(32.dp),
          ) {
            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(15.dp))
          }
        }
      }
    }
  }
}
