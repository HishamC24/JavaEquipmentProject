import os

# 5.3.26


def generate_tree(folder_path, prefix="", is_last=True, show_root=True):
    """
    Generate a nicely formatted tree structure for the specified folder and its contents,
    using unicode characters for branching.
    """
    if not os.path.exists(folder_path):
        print(f"Folder '{folder_path}' does not exist.")
        return

    basename = os.path.basename(folder_path.rstrip(os.sep))
    if show_root:
        print(basename)

    def inner(path, prefix, is_last):
        entries = sorted(os.listdir(path))
        n_entries = len(entries)
        for idx, name in enumerate(entries):
            sub_path = os.path.join(path, name)
            is_last_entry = idx == n_entries - 1
            connector = "└─ " if is_last_entry else "├─ "
            print(prefix + connector + name)
            if os.path.isdir(sub_path):
                child_prefix = prefix + ("   " if is_last_entry else "│  ")
                inner(sub_path, child_prefix, is_last_entry)

    inner(folder_path, prefix, is_last)


if __name__ == "__main__":
    folder_path = input("Enter folder path: ").strip()
    generate_tree(folder_path)
